package com.acmgrade.web.imports;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import com.acmgrade.domain.shared.enums.StudentStatus;
import com.acmgrade.infra.persistence.entity.AttendanceRecordEntity;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.entity.NowcoderContestEntity;
import com.acmgrade.infra.persistence.entity.NowcoderScoreEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.AttendanceRecordRepository;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.imports.ImportSessionStore.ImportSession;
import com.acmgrade.web.imports.dto.ImportConfirmResponse;
import com.acmgrade.web.imports.dto.ImportPreviewResponse;
import com.acmgrade.web.imports.dto.ImportPreviewRowError;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImportServiceImpl implements ImportService {

    private final ImportSessionStore sessionStore;
    private final StudentRepository studentRepository;
    private final ExamPeriodRepository periodRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final NowcoderContestRepository nowcoderContestRepository;
    private final NowcoderScoreRepository nowcoderScoreRepository;
    private final CodeforcesRecordRepository codeforcesRecordRepository;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public ImportServiceImpl(ImportSessionStore sessionStore,
                             StudentRepository studentRepository,
                             ExamPeriodRepository periodRepository,
                             AttendanceRecordRepository attendanceRecordRepository,
                             NowcoderContestRepository nowcoderContestRepository,
                             NowcoderScoreRepository nowcoderScoreRepository,
                             CodeforcesRecordRepository codeforcesRecordRepository,
                             AuditLogService auditLogService,
                             ObjectMapper objectMapper) {
        this.sessionStore = sessionStore;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.nowcoderContestRepository = nowcoderContestRepository;
        this.nowcoderScoreRepository = nowcoderScoreRepository;
        this.codeforcesRecordRepository = codeforcesRecordRepository;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public ImportPreviewResponse preview(String type, MultipartFile file) {
        List<Map<String, String>> rows = readRows(file);
        List<ImportPreviewRowError> errors = new ArrayList<>();
        List<Map<String, String>> validRows = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();
        int rowNumber = 2;
        for (Map<String, String> row : rows) {
            try {
                validateRow(type, row, rowNumber, seenKeys);
                validRows.add(row);
            } catch (Exception ex) {
                errors.add(new ImportPreviewRowError(rowNumber, ex.getMessage()));
            }
            rowNumber++;
        }
        String token = UUID.randomUUID().toString();
        ImportPreviewResponse response = new ImportPreviewResponse(token, type, rows.size(), validRows.size(), errors.size(), errors);
        sessionStore.put(token, new ImportSession(type, validRows, response));
        return response;
    }

    @Override
    @Transactional
    public ImportConfirmResponse confirm(String type, String previewToken) {
        ImportSession session = sessionStore.remove(previewToken);
        if (session == null || !Objects.equals(session.type(), type)) {
            throw new BusinessException(ErrorCode.IMPORT_PREVIEW_NOT_FOUND);
        }
        int imported = 0;
        int updated = 0;
        int skipped = 0;
        for (Map<String, String> row : session.rows()) {
            switch (type) {
                case "students" -> {
                    var result = importStudent(row);
                    imported += result.importedCount();
                    updated += result.updatedCount();
                    skipped += result.skippedCount();
                }
                case "attendance" -> {
                    var result = importAttendance(row);
                    imported += result.importedCount();
                    updated += result.updatedCount();
                    skipped += result.skippedCount();
                }
                case "nowcoder" -> {
                    var result = importNowcoderScore(row);
                    imported += result.importedCount();
                    updated += result.updatedCount();
                    skipped += result.skippedCount();
                }
                case "codeforces" -> {
                    var result = importCodeforces(row);
                    imported += result.importedCount();
                    updated += result.updatedCount();
                    skipped += result.skippedCount();
                }
                default -> throw new BusinessException(ErrorCode.FILE_TYPE_INVALID);
            }
        }
        auditLogService.record("IMPORT_CONFIRM", type, previewToken, session.previewResponse(), Map.of("imported", imported, "updated", updated, "skipped", skipped));
        return new ImportConfirmResponse(imported, updated, skipped);
    }

    @Override
    public byte[] template(String type) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("template");
            List<String> headers = headers(type);
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                header.createCell(i).setCellValue(headers.get(i));
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, e.getMessage());
        }
    }

    @Override
    public String fileName(String type) {
        return type + "-template.xlsx";
    }

    private List<String> headers(String type) {
        return switch (type) {
            case "students" -> List.of("studentNo", "name", "className", "grade", "phone", "email", "codeforcesHandle", "codeforcesUserId", "nowcoderHandle", "nowcoderUserId", "status");
            case "attendance" -> List.of("periodId", "studentId", "requiredCount", "presentCount", "lateCount", "leaveCount", "absentCount", "remark");
            case "nowcoder" -> List.of("contestId", "studentId", "rank", "solvedCount", "source", "manualOverride", "overrideReason", "updatedBy", "remark", "rawData");
            case "codeforces" -> List.of("periodId", "studentId", "totalSolved", "difficultyStats", "rating", "maxRating", "contestCount", "source", "manualOverride", "overrideReason", "updatedBy", "rawData");
            default -> throw new BusinessException(ErrorCode.FILE_TYPE_INVALID);
        };
    }

    private void validateRow(String type, Map<String, String> row, int rowNumber, Set<String> seenKeys) {
        for (String header : headers(type)) {
            if (!row.containsKey(header)) {
                throw new IllegalArgumentException("缂哄皯鍒? " + header);
            }
        }
        for (String field : requiredFields(type)) {
            if (blankToNull(row.get(field)) == null) {
                throw new IllegalArgumentException("绗? " + rowNumber + " 琛屽繀椤诲～鍐? " + field);
            }
        }
        String key = uniqueKey(type, row);
        if (key != null && !seenKeys.add(key)) {
            throw new IllegalArgumentException("绗? " + rowNumber + " 琛屾暟鎹凡閲嶅: " + key);
        }
    }

    private List<String> requiredFields(String type) {
        return switch (type) {
            case "students" -> List.of("studentNo", "name");
            case "attendance" -> List.of("periodId", "studentId", "requiredCount", "presentCount", "lateCount", "leaveCount", "absentCount");
            case "nowcoder" -> List.of("contestId", "studentId", "rank", "solvedCount");
            case "codeforces" -> List.of("periodId", "studentId", "totalSolved", "rating", "maxRating", "contestCount");
            default -> throw new BusinessException(ErrorCode.FILE_TYPE_INVALID);
        };
    }

    private String uniqueKey(String type, Map<String, String> row) {
        return switch (type) {
            case "students" -> blankToNull(row.get("studentNo"));
            case "attendance" -> blankToNull(row.get("periodId")) + ":" + blankToNull(row.get("studentId"));
            case "nowcoder" -> blankToNull(row.get("contestId")) + ":" + blankToNull(row.get("studentId"));
            case "codeforces" -> blankToNull(row.get("periodId")) + ":" + blankToNull(row.get("studentId"));
            default -> null;
        };
    }
    private void validateRow(String type, Map<String, String> row) {
        for (String header : headers(type)) {
            if (!row.containsKey(header)) {
                throw new IllegalArgumentException("缺少列: " + header);
            }
        }
    }

    private List<Map<String, String>> readRows(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            DataFormatter formatter = new DataFormatter(Locale.CHINA);
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(formatter.formatCellValue(cell).trim());
            }
            List<Map<String, String>> rows = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                Map<String, String> values = new LinkedHashMap<>();
                boolean empty = true;
                for (int c = 0; c < headers.size(); c++) {
                    Cell cell = row.getCell(c);
                    String value = formatter.formatCellValue(cell).trim();
                    values.put(headers.get(c), value);
                    if (!value.isBlank()) {
                        empty = false;
                    }
                }
                if (!empty) {
                    rows.add(values);
                }
            }
            return rows;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.REQUEST_BODY_INVALID, e.getMessage());
        }
    }

    private ImportResult importStudent(Map<String, String> row) {
        String studentNo = row.get("studentNo");
        StudentEntity entity = studentRepository.findByStudentNo(studentNo).orElseGet(StudentEntity::new);
        boolean exists = entity.getId() != null;
        entity.setStudentNo(studentNo);
        entity.setName(row.get("name"));
        entity.setClassName(blankToNull(row.get("className")));
        entity.setGrade(blankToNull(row.get("grade")));
        entity.setPhone(blankToNull(row.get("phone")));
        entity.setEmail(blankToNull(row.get("email")));
        entity.setCodeforcesHandle(blankToNull(row.get("codeforcesHandle")));
        entity.setCodeforcesUserId(blankToNull(row.get("codeforcesUserId")));
        entity.setNowcoderHandle(blankToNull(row.get("nowcoderHandle")));
        entity.setNowcoderUserId(blankToNull(row.get("nowcoderUserId")));
        entity.setStatus(StudentStatus.valueOf((row.get("status").isBlank() ? "ACTIVE" : row.get("status")).trim().toUpperCase(Locale.ROOT)));
        studentRepository.save(entity);
        return exists ? ImportResult.updated() : ImportResult.imported();
    }

    private ImportResult importAttendance(Map<String, String> row) {
        Long periodId = Long.valueOf(row.get("periodId"));
        Long studentId = Long.valueOf(row.get("studentId"));
        AttendanceRecordEntity entity = attendanceRecordRepository.findByPeriodIdAndStudentId(periodId, studentId).orElseGet(AttendanceRecordEntity::new);
        boolean exists = entity.getId() != null;
        entity.setPeriodId(periodId);
        entity.setStudentId(studentId);
        entity.setRequiredCount(new BigDecimal(row.get("requiredCount")));
        entity.setPresentCount(new BigDecimal(row.get("presentCount")));
        entity.setLateCount(new BigDecimal(row.get("lateCount")));
        entity.setLeaveCount(new BigDecimal(row.get("leaveCount")));
        entity.setAbsentCount(new BigDecimal(row.get("absentCount")));
        entity.setRemark(blankToNull(row.get("remark")));
        attendanceRecordRepository.save(entity);
        return exists ? ImportResult.updated() : ImportResult.imported();
    }

    private ImportResult importNowcoderScore(Map<String, String> row) {
        Long contestId = Long.valueOf(row.get("contestId"));
        Long studentId = Long.valueOf(row.get("studentId"));
        NowcoderScoreEntity entity = nowcoderScoreRepository.findByContestIdAndStudentId(contestId, studentId).orElseGet(NowcoderScoreEntity::new);
        boolean exists = entity.getId() != null;
        entity.setContestId(contestId);
        entity.setStudentId(studentId);
        entity.setRank(blankToNull(row.get("rank")) == null ? null : Integer.valueOf(row.get("rank")));
        entity.setSolvedCount(blankToNull(row.get("solvedCount")) == null ? null : Integer.valueOf(row.get("solvedCount")));
        entity.setSource(PlatformDataSourceType.valueOf((blankToNull(row.get("source")) == null ? "IMPORT" : row.get("source")).trim().toUpperCase(Locale.ROOT)));
        entity.setManualOverride(Boolean.parseBoolean(row.getOrDefault("manualOverride", "false")));
        entity.setOverrideReason(blankToNull(row.get("overrideReason")));
        entity.setUpdatedBy(blankToNull(row.get("updatedBy")));
        entity.setRemark(blankToNull(row.get("remark")));
        entity.setRawData(blankToNull(row.get("rawData")));
        nowcoderScoreRepository.save(entity);
        return exists ? ImportResult.updated() : ImportResult.imported();
    }

    private ImportResult importCodeforces(Map<String, String> row) {
        Long periodId = Long.valueOf(row.get("periodId"));
        Long studentId = Long.valueOf(row.get("studentId"));
        CodeforcesRecordEntity entity = codeforcesRecordRepository.findByPeriodIdAndStudentId(periodId, studentId).orElseGet(CodeforcesRecordEntity::new);
        boolean exists = entity.getId() != null;
        entity.setPeriodId(periodId);
        entity.setStudentId(studentId);
        entity.setTotalSolved(blankToNull(row.get("totalSolved")) == null ? null : Integer.valueOf(row.get("totalSolved")));
        entity.setDifficultyStats(blankToNull(row.get("difficultyStats")));
        entity.setRating(blankToNull(row.get("rating")) == null ? null : Integer.valueOf(row.get("rating")));
        entity.setMaxRating(blankToNull(row.get("maxRating")) == null ? null : Integer.valueOf(row.get("maxRating")));
        entity.setContestCount(blankToNull(row.get("contestCount")) == null ? null : Integer.valueOf(row.get("contestCount")));
        entity.setSource(PlatformDataSourceType.valueOf((blankToNull(row.get("source")) == null ? "IMPORT" : row.get("source")).trim().toUpperCase(Locale.ROOT)));
        entity.setManualOverride(Boolean.parseBoolean(row.getOrDefault("manualOverride", "false")));
        entity.setOverrideReason(blankToNull(row.get("overrideReason")));
        entity.setUpdatedBy(blankToNull(row.get("updatedBy")));
        entity.setRawData(blankToNull(row.get("rawData")));
        codeforcesRecordRepository.save(entity);
        return exists ? ImportResult.updated() : ImportResult.imported();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record ImportResult(int importedCount, int updatedCount, int skippedCount) {
        private static ImportResult imported() { return new ImportResult(1, 0, 0); }
        private static ImportResult updated() { return new ImportResult(0, 1, 0); }
    }
}
