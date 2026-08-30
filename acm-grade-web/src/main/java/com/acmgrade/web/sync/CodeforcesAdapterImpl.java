package com.acmgrade.web.sync;

import com.acmgrade.infra.config.AcmGradeProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CodeforcesAdapterImpl implements CodeforcesAdapter {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public CodeforcesAdapterImpl(AcmGradeProperties properties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().baseUrl(properties.getPlatformApi().getCodeforcesBaseUrl()).build();
    }

    @Override
    public CodeforcesSyncResult fetchStudent(String handle) {
        if (handle == null || handle.isBlank()) {
            return new CodeforcesSyncResult("{}", 0, "{}", null, null, 0);
        }
        try {
            String profileRaw = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/user.info").queryParam("handles", handle).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(String.class);
            JsonNode profile = objectMapper.readTree(profileRaw);
            JsonNode profileItem = profile.path("result").isArray() && profile.path("result").size() > 0
                    ? profile.path("result").get(0)
                    : objectMapper.createObjectNode();

            String statusRaw = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/user.status").queryParam("handle", handle).queryParam("from", 1).queryParam("count", 500).build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(String.class);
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
        } catch (Exception e) {
            return new CodeforcesSyncResult("{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}", 0, "{}", null, null, 0);
        }
    }
}
