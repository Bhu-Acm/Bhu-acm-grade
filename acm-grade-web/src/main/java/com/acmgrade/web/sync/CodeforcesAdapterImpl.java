package com.acmgrade.web.sync;

import com.acmgrade.infra.config.AcmGradeProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CodeforcesAdapterImpl implements CodeforcesAdapter {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final Semaphore limiter;

    public CodeforcesAdapterImpl(AcmGradeProperties properties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.limiter = new Semaphore(Math.max(1, properties.getPlatformApi().getRateLimit()));
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getPlatformApi().getTimeoutMs());
        requestFactory.setReadTimeout(properties.getPlatformApi().getTimeoutMs());
        this.restClient = RestClient.builder()
                .baseUrl(properties.getPlatformApi().getCodeforcesBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public CodeforcesSyncResult fetchStudent(String handle) {
        if (handle == null || handle.isBlank()) {
            return new CodeforcesSyncResult("{}", 0, "{}", null, null, 0);
        }
        return withRetry(() -> {
            String profileRaw = getJson("/user.info", builder -> builder.queryParam("handles", handle));
            JsonNode profile = objectMapper.readTree(profileRaw);
            JsonNode profileItem = profile.path("result").isArray() && profile.path("result").size() > 0
                    ? profile.path("result").get(0)
                    : objectMapper.createObjectNode();

            String statusRaw = getJson("/user.status", builder -> builder.queryParam("handle", handle).queryParam("from", 1).queryParam("count", 500));
            JsonNode submissions = objectMapper.readTree(statusRaw);
            Set<String> solvedProblems = new HashSet<>();
            Map<String, Integer> difficultyStats = new HashMap<>();
            if (submissions.path("result").isArray()) {
                for (JsonNode item : submissions.path("result")) {
                    if (!"OK".equals(item.path("verdict").asText())) {
                        continue;
                    }
                    JsonNode problem = item.path("problem");
                    String key = problem.path("contestId").asText() + "-" + problem.path("index").asText();
                    solvedProblems.add(key);
                    int rating = problem.path("rating").asInt(0);
                    if (rating >= 800 && rating <= 1000) {
                        difficultyStats.merge("800-1000", 1, Integer::sum);
                    } else if (rating >= 1100 && rating <= 1300) {
                        difficultyStats.merge("1100-1300", 1, Integer::sum);
                    } else if (rating >= 1400 && rating <= 1600) {
                        difficultyStats.merge("1400-1600", 1, Integer::sum);
                    } else if (rating >= 1700) {
                        difficultyStats.merge("1700+", 1, Integer::sum);
                    }
                }
            }
            return new CodeforcesSyncResult(
                    objectMapper.writeValueAsString(Map.of("profile", profileItem, "submissions", submissions.path("result"))),
                    solvedProblems.size(),
                    objectMapper.writeValueAsString(difficultyStats),
                    profileItem.path("rating").isMissingNode() ? null : profileItem.path("rating").asInt(),
                    profileItem.path("maxRating").isMissingNode() ? null : profileItem.path("maxRating").asInt(),
                    solvedProblems.size() == 0 ? 0 : submissions.path("result").size());
        });
    }

    private String getJson(String path, java.util.function.Consumer<org.springframework.web.util.UriBuilder> queryCustomizer) {
        return withRetry(() -> {
            acquire();
            try {
                return restClient.get()
                        .uri(uriBuilder -> {
                            queryCustomizer.accept(uriBuilder.path(path));
                            return uriBuilder.build();
                        })
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(String.class);
            } finally {
                limiter.release();
            }
        });
    }

    private <T> T withRetry(SupplierWithException<T> supplier) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                return supplier.get();
            } catch (RuntimeException ex) {
                last = ex;
                sleep(150L * attempt);
            } catch (Exception ex) {
                last = new RuntimeException(ex);
                sleep(150L * attempt);
            }
        }
        throw last == null ? new RuntimeException("Codeforces request failed") : last;
    }

    private void acquire() {
        try {
            limiter.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    private interface SupplierWithException<T> {
        T get() throws Exception;
    }
}
