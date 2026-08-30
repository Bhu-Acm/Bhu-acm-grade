package com.acmgrade.web;

import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.infra.persistence.repository.PlatformSyncLogRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformSyncIntegrationTests {

    private static final HttpServer stubServer = createServer();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private NowcoderContestRepository nowcoderContestRepository;

    @Autowired
    private NowcoderScoreRepository nowcoderScoreRepository;

    @Autowired
    private CodeforcesRecordRepository codeforcesRecordRepository;

    @Autowired
    private PlatformSyncLogRepository platformSyncLogRepository;

    @AfterAll
    static void stopServer() {
        if (stubServer != null) {
            stubServer.stop(0);
        }
    }

    private static HttpServer createServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
            server.createContext("/papers/user_test_records", PlatformSyncIntegrationTests::handleNowcoderRecords);
            server.createContext("/papers/usertestinfo", PlatformSyncIntegrationTests::handleNowcoderDetail);
            server.createContext("/user.info", PlatformSyncIntegrationTests::handleCodeforcesUserInfo);
            server.createContext("/user.status", PlatformSyncIntegrationTests::handleCodeforcesUserStatus);
            server.setExecutor(Executors.newCachedThreadPool());
            server.start();
            return server;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String baseUrl = "http://127.0.0.1:" + stubServer.getAddress().getPort();
        registry.add("acm-grade.platform-api.nowcoder-base-url", () -> baseUrl);
        registry.add("acm-grade.platform-api.codeforces-base-url", () -> baseUrl);
    }

    @Test
    void shouldSyncNowcoderAndCodeforcesData() throws Exception {
        String adminToken = login("admin", "Admin@12345");
        long periodId = createPeriod(adminToken);
        long studentId = createStudent(adminToken);

        mockMvc.perform(post("/api/students/" + studentId + "/nowcoder/sync")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notNullValue()));

        mockMvc.perform(post("/api/students/" + studentId + "/codeforces/sync")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notNullValue()));

        await(() -> nowcoderContestRepository.findAll().size() >= 1 && nowcoderScoreRepository.findAll().size() >= 1
                && codeforcesRecordRepository.findAll().stream().anyMatch(record -> record.getStudentId().equals(studentId)));

        var contest = nowcoderContestRepository.findAll().getFirst();
        var score = nowcoderScoreRepository.findByContestIdAndStudentId(contest.getId(), studentId).orElseThrow();
        var codeforces = codeforcesRecordRepository.findByPeriodIdAndStudentId(periodId, studentId).orElseThrow();

        assertThat(contest.getPaperId()).isEqualTo(1001L);
        assertThat(score.getRank()).isEqualTo(2);
        assertThat(score.getSolvedCount()).isEqualTo(4);
        assertThat(codeforces.getTotalSolved()).isEqualTo(2);
        assertThat(codeforces.getRating()).isEqualTo(1600);
        assertThat(platformSyncLogRepository.count()).isGreaterThanOrEqualTo(2);
        assertThat(studentRepository.findById(studentId)).isPresent();
    }

    @Test
    void shouldDenyStudentSyncAccess() throws Exception {
        String studentToken = login("student", "Student@12345");
        mockMvc.perform(post("/api/students/1/nowcoder/sync")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRetryExistingCodeforcesSyncLogWithoutCreatingNewLog() throws Exception {
        String adminToken = login("admin", "Admin@12345");
        createPeriod(adminToken);
        long studentId = createStudent(adminToken);

        String response = mockMvc.perform(post("/api/students/" + studentId + "/codeforces/sync")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number logId = com.jayway.jsonpath.JsonPath.read(response, "$.data.id");

        await(() -> platformSyncLogRepository.findById(logId.longValue())
                .map(log -> log.getStatus() == PlatformSyncStatus.SUCCESS || log.getStatus() == PlatformSyncStatus.FAILED)
                .orElse(false));

        long before = platformSyncLogRepository.count();
        mockMvc.perform(post("/api/platform-sync/" + logId.longValue() + "/retry")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(logId.longValue()));

        await(() -> platformSyncLogRepository.count() == before);
    }

    private long createPeriod(String adminToken) throws Exception {
        String response = mockMvc.perform(post("/api/periods")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Sync Period %s",
                                  "startDate":"2026-08-01",
                                  "endDate":"2026-08-31",
                                  "ruleVersionId":1
                                }
                                """.formatted(System.nanoTime())))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number id = com.jayway.jsonpath.JsonPath.read(response, "$.data.id");
        mockMvc.perform(post("/api/periods/" + id + "/close")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/periods/" + id + "/reopen")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        return id.longValue();
    }

    private long createStudent(String adminToken) throws Exception {
        String suffix = String.valueOf(System.nanoTime());
        String response = mockMvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentNo":"20269999%s",
                                  "name":"同步学生",
                                  "className":"ACM-1",
                                  "grade":"2026",
                                  "codeforcesHandle":"cf-sync-%s",
                                  "codeforcesUserId":"cf-1-%s",
                                  "nowcoderHandle":"nc-sync-%s",
                                  "nowcoderUserId":"nc-1-%s",
                                  "status":"ACTIVE"
                                }
                                """.formatted(suffix, suffix, suffix, suffix, suffix)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number id = com.jayway.jsonpath.JsonPath.read(response, "$.data.id");
        return id.longValue();
    }
    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.data.accessToken");
    }

    private void await(Check check) throws InterruptedException {
        for (int i = 0; i < 60; i++) {
            if (check.ok()) {
                return;
            }
            Thread.sleep(200);
        }
        throw new AssertionError("timeout waiting for async sync");
    }

    private interface Check {
        boolean ok();
    }

    private static void handleNowcoderRecords(HttpExchange exchange) throws IOException {
        respond(exchange, """
                {
                  "code":0,
                  "msg":"OK",
                  "data":[
                    {
                      "paperId":1001,
                      "paperName":"Nowcoder Weekly 1",
                      "numberRank":2,
                      "rightCount":4,
                      "questionCount":6,
                      "paperOpenCount":100,
                      "score":90,
                      "paperScore":100,
                      "createTime":1786886400000,
                      "finishTime":1786890000000,
                      "reportLink":"https://example.com/report/1001"
                    }
                  ]
                }
                """);
    }

    private static void handleNowcoderDetail(HttpExchange exchange) throws IOException {
        respond(exchange, """
                {
                  "code":0,
                  "msg":"OK",
                  "data":[
                    {
                      "paperId":1001,
                      "paperName":"Nowcoder Weekly 1",
                      "numberRank":2,
                      "rightCount":4,
                      "questionCount":6,
                      "paperOpenCount":100,
                      "score":90,
                      "paperScore":100,
                      "createTime":1786886400000,
                      "finishTime":1786890000000,
                      "reportLink":"https://example.com/report/1001"
                    }
                  ]
                }
                """);
    }

    private static void handleCodeforcesUserInfo(HttpExchange exchange) throws IOException {
        respond(exchange, """
                {
                  "status":"OK",
                  "result":[{"rating":1600,"maxRating":1700}]
                }
                """);
    }

    private static void handleCodeforcesUserStatus(HttpExchange exchange) throws IOException {
        respond(exchange, """
                {
                  "status":"OK",
                  "result":[
                    {"verdict":"OK","problem":{"contestId":1,"index":"A","rating":800}},
                    {"verdict":"OK","problem":{"contestId":2,"index":"B","rating":1400}}
                  ]
                }
                """);
    }

    private static void respond(HttpExchange exchange, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
