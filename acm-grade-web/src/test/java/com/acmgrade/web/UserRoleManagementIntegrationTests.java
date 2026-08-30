package com.acmgrade.web;

import com.acmgrade.infra.persistence.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserRoleManagementIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void shouldCreateUserAndWriteAuditLog() throws Exception {
        String token = loginAsAdmin();
        long before = auditLogRepository.count();

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username":"alice",
                                  "password":"Alice@12345",
                                  "studentId":1001,
                                  "status":"ACTIVE",
                                  "roleCodes":["COACH"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.roleCodes[0]").value("COACH"));

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "20")
                        .param("keyword", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].username").value("alice"));

        org.junit.jupiter.api.Assertions.assertTrue(auditLogRepository.count() > before);
    }

    @Test
    void shouldCreateRoleAndUpdatePermissions() throws Exception {
        String token = loginAsAdmin();

        String createResponse = mockMvc.perform(post("/api/roles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code":"MENTOR",
                                  "name":"导师",
                                  "description":"导师角色",
                                  "enabled":true,
                                  "permissionCodes":["auth:me","dashboard:view"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("MENTOR"))
                .andExpect(jsonPath("$.data.permissionCodes", hasItems("auth:me", "dashboard:view")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer roleId = com.jayway.jsonpath.JsonPath.read(createResponse, "$.data.id");

        mockMvc.perform(get("/api/roles")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "20")
                        .param("keyword", "MENTOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].code").value("MENTOR"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/roles/" + roleId + "/permissions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"permissionCodes":["auth:me","user:read","user:write"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissionCodes", hasItems("auth:me", "user:read", "user:write")));
    }

    private String loginAsAdmin() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"Admin@12345"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.data.accessToken");
    }
}
