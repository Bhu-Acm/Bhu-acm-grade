package com.acmgrade.web;

import com.acmgrade.infra.persistence.repository.AuditLogRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentPeriodAttendanceIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void shouldManageStudentsPeriodsAndAttendance() throws Exception {
        String adminToken = login("admin", "Admin@12345");
        String coachToken = login("coach", "Coach@12345");
        long before = auditLogRepository.count();

        String studentResponse = mockMvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentNo":"2026001",
                                  "name":"张三",
                                  "className":"ACM-1",
                                  "grade":"2026",
                                  "phone":"13800000000",
                                  "email":"zhangsan@example.com",
                                  "codeforcesHandle":"zhangsan_cf",
                                  "codeforcesUserId":"10001",
                                  "nowcoderHandle":"zhangsan_nc",
                                  "nowcoderUserId":"20001",
                                  "status":"ACTIVE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number studentId = com.jayway.jsonpath.JsonPath.read(studentResponse, "$.data.id");
        long studentIdValue = studentId.longValue();

        mockMvc.perform(get("/api/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "20")
                        .param("keyword", "2026001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].studentNo").value("2026001"));

        mockMvc.perform(get("/api/students/" + studentIdValue + "/platform-profiles")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.codeforcesHandle").value("zhangsan_cf"));

        mockMvc.perform(put("/api/students/" + studentIdValue + "/platform-profiles")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codeforcesHandle":"zhangsan_cf2",
                                  "codeforcesUserId":"10002",
                                  "nowcoderHandle":"zhangsan_nc2",
                                  "nowcoderUserId":"20002"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.codeforcesHandle").value("zhangsan_cf2"));

        String periodResponse = mockMvc.perform(post("/api/periods")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"2026 Spring",
                                  "startDate":"2026-03-01",
                                  "endDate":"2026-06-30",
                                  "ruleVersionId":1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notNullValue()))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number periodId = com.jayway.jsonpath.JsonPath.read(periodResponse, "$.data.id");
        long periodIdValue = periodId.longValue();

        mockMvc.perform(post("/api/periods/" + periodIdValue + "/attendance")
                        .header("Authorization", "Bearer " + coachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":%s,
                                  "requiredCount":10,
                                  "presentCount":8,
                                  "lateCount":1,
                                  "leaveCount":1,
                                  "absentCount":0,
                                  "remark":"正常"
                                }
                                """.formatted(studentIdValue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value((int) studentIdValue));

        String attendanceResponse = mockMvc.perform(get("/api/periods/" + periodIdValue + "/attendance")
                        .header("Authorization", "Bearer " + coachToken)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].studentId").value((int) studentIdValue))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number attendanceId = com.jayway.jsonpath.JsonPath.read(attendanceResponse, "$.data.content[0].id");
        long attendanceIdValue = attendanceId.longValue();

        mockMvc.perform(put("/api/attendance/" + attendanceIdValue)
                        .header("Authorization", "Bearer " + coachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":%s,
                                  "requiredCount":10,
                                  "presentCount":9,
                                  "lateCount":1,
                                  "leaveCount":0,
                                  "absentCount":0,
                                  "remark":"更新后"
                                }
                                """.formatted(studentIdValue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.presentCount").value(9));

        mockMvc.perform(post("/api/periods/" + periodIdValue + "/close")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        mockMvc.perform(put("/api/attendance/" + attendanceIdValue)
                        .header("Authorization", "Bearer " + coachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId":%s,
                                  "requiredCount":10,
                                  "presentCount":10,
                                  "lateCount":0,
                                  "leaveCount":0,
                                  "absentCount":0,
                                  "remark":"禁止修改"
                                }
                                """.formatted(studentIdValue)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PERIOD_LOCKED"));

        mockMvc.perform(post("/api/periods/" + periodIdValue + "/reopen")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        mockMvc.perform(delete("/api/attendance/" + attendanceIdValue)
                        .header("Authorization", "Bearer " + coachToken))
                .andExpect(status().isOk());

        Assertions.assertTrue(auditLogRepository.count() > before);
    }

    @Test
    void shouldBlockStudentFromManagementApisAndValidateRequests() throws Exception {
        String studentToken = login("student", "Student@12345");

        mockMvc.perform(get("/api/students")
                        .header("Authorization", "Bearer " + studentToken)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));

        String adminToken = login("admin", "Admin@12345");
        mockMvc.perform(post("/api/periods")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"2026 Invalid",
                                  "startDate":"2026-06-30",
                                  "endDate":"2026-03-01",
                                  "ruleVersionId":1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PERIOD_INVALID_DATE_RANGE"));
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.data.accessToken");
    }
}
