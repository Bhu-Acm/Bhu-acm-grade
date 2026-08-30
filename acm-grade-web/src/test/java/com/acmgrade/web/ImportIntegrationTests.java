package com.acmgrade.web;

import com.acmgrade.infra.persistence.repository.StudentRepository;
import java.io.ByteArrayOutputStream;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImportIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void shouldPreviewAndConfirmStudentImport() throws Exception {
        String adminToken = login("admin", "Admin@12345");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                createStudentsWorkbook());

        mockMvc.perform(get("/api/imports/templates/students")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/octet-stream"));

        String previewResponse = mockMvc.perform(multipart("/api/imports/students/preview")
                        .file(file)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.previewToken", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = com.jayway.jsonpath.JsonPath.read(previewResponse, "$.data.previewToken");
        mockMvc.perform(post("/api/imports/students/confirm")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"previewToken":"%s"}
                                """.formatted(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.importedCount").value(1));

        assertThat(studentRepository.findByStudentNo("I2026001")).isPresent();
    }

    @Test
    void shouldRejectBlankRequiredStudentFieldsDuringPreview() throws Exception {
        String adminToken = login("admin", "Admin@12345");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                createInvalidStudentsWorkbook());

        mockMvc.perform(multipart("/api/imports/students/preview")
                        .file(file)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.invalidRows").value(1))
                .andExpect(jsonPath("$.data.errors[0].rowNumber").value(2));
    }

    private byte[] createStudentsWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("students");
            var header = sheet.createRow(0);
            String[] columns = {
                    "studentNo", "name", "className", "grade", "phone", "email",
                    "codeforcesHandle", "codeforcesUserId", "nowcoderHandle", "nowcoderUserId", "status"
            };
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("I2026001");
            row.createCell(1).setCellValue("导入学生");
            row.createCell(2).setCellValue("ACM-1");
            row.createCell(3).setCellValue("2026");
            row.createCell(4).setCellValue("13800000000");
            row.createCell(5).setCellValue("import@example.com");
            row.createCell(6).setCellValue("cf-import");
            row.createCell(7).setCellValue("cf-import-id");
            row.createCell(8).setCellValue("nc-import");
            row.createCell(9).setCellValue("nc-import-id");
            row.createCell(10).setCellValue("ACTIVE");
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private byte[] createInvalidStudentsWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("students");
            var header = sheet.createRow(0);
            String[] columns = {
                    "studentNo", "name", "className", "grade", "phone", "email",
                    "codeforcesHandle", "codeforcesUserId", "nowcoderHandle", "nowcoderUserId", "status"
            };
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("");
            row.createCell(1).setCellValue("缺失学号");
            row.createCell(2).setCellValue("ACM-1");
            row.createCell(3).setCellValue("2026");
            row.createCell(10).setCellValue("ACTIVE");
            workbook.write(out);
            return out.toByteArray();
        }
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
}
