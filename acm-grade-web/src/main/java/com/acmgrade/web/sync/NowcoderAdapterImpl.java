package com.acmgrade.web.sync;

import com.acmgrade.infra.config.AcmGradeProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NowcoderAdapterImpl implements NowcoderAdapter {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final Semaphore limiter;

    public NowcoderAdapterImpl(AcmGradeProperties properties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.limiter = new Semaphore(Math.max(1, properties.getPlatformApi().getRateLimit()));
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getPlatformApi().getTimeoutMs());
        requestFactory.setReadTimeout(properties.getPlatformApi().getTimeoutMs());
        this.restClient = RestClient.builder()
                .baseUrl(properties.getPlatformApi().getNowcoderBaseUrl())
                .requestFactory(requestFactory)
                .defaultHeaders(headers -> {
                    if (properties.getPlatformApi().getNowcoderApiKey() != null && !properties.getPlatformApi().getNowcoderApiKey().isBlank()) {
                        headers.add("api_key", properties.getPlatformApi().getNowcoderApiKey());
                    }
                    if (properties.getPlatformApi().getNowcoderBearerToken() != null && !properties.getPlatformApi().getNowcoderBearerToken().isBlank()) {
                        headers.setBearerAuth(properties.getPlatformApi().getNowcoderBearerToken());
                    }
                })
                .build();
    }

    @Override
    public NowcoderUserRecordsResult fetchUserRecords(String userKey, Long startTimeMillis, Long endTimeMillis) {
        JsonNode root = getJson("/papers/user_test_records", builder -> {
            builder.queryParam("userKey", userKey);
            if (startTimeMillis != null) {
                builder.queryParam("startTime", startTimeMillis);
            }
            if (endTimeMillis != null) {
                builder.queryParam("endTime", endTimeMillis);
            }
        });
        List<NowcoderPaperRecord> records = parseRecords(root);
        return new NowcoderUserRecordsResult(userKey, records, root.toString());
    }

    @Override
    public NowcoderPaperRecord fetchPaperRecord(String userKey, Long paperId) {
        JsonNode root = getJson("/papers/usertestinfo", builder -> {
            builder.queryParam("userkey", userKey);
            builder.queryParam("paperId", paperId);
        });
        List<NowcoderPaperRecord> records = parseRecords(root);
        if (!records.isEmpty()) {
            return records.getFirst();
        }
        return new NowcoderPaperRecord(paperId, null, null, null, null, null, null, null, null, null, null, root.toString());
    }

    private JsonNode getJson(String path, java.util.function.Consumer<org.springframework.web.util.UriBuilder> queryCustomizer) {
        return withRetry(() -> {
            acquire();
            try {
                String body = restClient.get()
                        .uri(uriBuilder -> {
                            queryCustomizer.accept(uriBuilder.path(path));
                            return uriBuilder.build();
                        })
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(String.class);
                return objectMapper.readTree(body);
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
        throw last == null ? new RuntimeException("Nowcoder request failed") : last;
    }

    private List<NowcoderPaperRecord> parseRecords(JsonNode root) {
        JsonNode data = root.path("data");
        JsonNode array = extractArray(data);
        List<NowcoderPaperRecord> records = new ArrayList<>();
        if (array != null && array.isArray()) {
            for (JsonNode node : array) {
                records.add(parseRecord(node));
            }
        } else if (data.isObject()) {
            JsonNode nested = extractArray(data.path("records"));
            if (nested == null) {
                nested = extractArray(data.path("list"));
            }
            if (nested != null && nested.isArray()) {
                for (JsonNode node : nested) {
                    records.add(parseRecord(node));
                }
            } else if (!data.isMissingNode()) {
                records.add(parseRecord(data));
            }
        }
        if (records.isEmpty() && root.isArray()) {
            for (JsonNode node : root) {
                records.add(parseRecord(node));
            }
        }
        return records;
    }

    private JsonNode extractArray(JsonNode node) {
        if (node != null && node.isArray()) {
            return node;
        }
        return null;
    }

    private NowcoderPaperRecord parseRecord(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return new NowcoderPaperRecord(null, null, null, null, null, null, null, null, null, null, null, null);
        }
        Long paperId = longValue(node, "paperId", "pid", "id");
        String paperName = textValue(node, "paperName", "name", "title");
        Integer numberRank = intValue(node, "numberRank", "rank");
        Integer rightCount = intValue(node, "rightCount", "solvedCount", "acceptedCount", "questionCount");
        Integer questionCount = intValue(node, "questionCount", "totalCount");
        Integer paperOpenCount = intValue(node, "paperOpenCount", "openCount", "participantCount");
        BigDecimal score = decimalValue(node, "score", "userScore");
        BigDecimal paperScore = decimalValue(node, "paperScore", "totalScore");
        Instant createdAt = instantValue(node, "createTime", "createdAt");
        Instant finishedAt = instantValue(node, "finishTime", "finishedAt");
        String reportLink = textValue(node, "reportLink", "url", "sourceUrl");
        return new NowcoderPaperRecord(
                paperId,
                paperName,
                numberRank,
                rightCount,
                questionCount,
                paperOpenCount,
                score,
                paperScore,
                createdAt,
                finishedAt,
                reportLink,
                node.toString());
    }

    private String textValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (!value.isMissingNode() && !value.isNull()) {
                String text = value.asText();
                if (!text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }

    private Long longValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (!value.isMissingNode() && !value.isNull() && value.canConvertToLong()) {
                return value.asLong();
            }
        }
        return null;
    }

    private Integer intValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (!value.isMissingNode() && !value.isNull() && value.canConvertToInt()) {
                return value.asInt();
            }
        }
        return null;
    }

    private BigDecimal decimalValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (!value.isMissingNode() && !value.isNull() && !value.asText().isBlank()) {
                try {
                    return new BigDecimal(value.asText());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }

    private Instant instantValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (!value.isMissingNode() && !value.isNull() && value.canConvertToLong()) {
                long millis = value.asLong();
                if (millis > 0) {
                    return Instant.ofEpochMilli(millis);
                }
            }
        }
        return null;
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
