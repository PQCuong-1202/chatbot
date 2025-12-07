// File: src/main/java/com/ai/chatbot/service/ExcelService.java
package com.ai.chatbot.service;

import com.ai.chatbot.entity.*;
import com.ai.chatbot.repository.ScheduleRepository;
import com.ai.chatbot.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelService {

    private final SubjectRepository subjectRepository;
    private final ScheduleRepository scheduleRepository;

    public Map<String, Object> processStudentExcel(MultipartFile file, Student student) throws IOException {
        log.info("Processing student Excel file: {}", file.getOriginalFilename());

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<Subject> subjects = new ArrayList<>();
            int rowCount = 0;

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header
                if (isRowEmpty(row)) continue;

                Subject subject = new Subject();
                subject.setStudent(student);
                subject.setSubjectCode(getCellStringValue(row.getCell(0)));
                subject.setSubjectName(getCellStringValue(row.getCell(1)));

                try {
                    subject.setCredits((int) getCellNumericValue(row.getCell(2)));
                } catch (Exception e) {
                    subject.setCredits(3); // Default value
                }

                try {
                    subject.setSemester((int) getCellNumericValue(row.getCell(3)));
                } catch (Exception e) {
                    subject.setSemester(1);
                }

                String typeStr = getCellStringValue(row.getCell(4)).toUpperCase();
                subject.setSubjectType("BẮT_BUỘC".equals(typeStr) ?
                        Subject.SubjectType.BẮT_BUỘC : Subject.SubjectType.TỰ_CHỌN);

                subject.setPrerequisite(getCellStringValue(row.getCell(5)));

                String statusStr = getCellStringValue(row.getCell(6)).toUpperCase();
                subject.setStatus("ĐÃ_HỌC".equals(statusStr) ?
                        Subject.SubjectStatus.ĐÃ_HỌC : Subject.SubjectStatus.CHƯA_HỌC);

                subjects.add(subject);
                rowCount++;
            }

            subjectRepository.saveAll(subjects);

            Map<String, Object> result = new HashMap<>();
            result.put("totalSubjects", subjects.size());
            result.put("processedRows", rowCount);
            result.put("fileName", file.getOriginalFilename());
            result.put("message", "File processed successfully");

            log.info("Processed {} subjects for student: {}", subjects.size(), student.getStudentCode());
            return result;

        } catch (Exception e) {
            log.error("Error processing Excel file: {}", e.getMessage(), e);
            throw new IOException("Failed to process Excel file: " + e.getMessage());
        }
    }

    public Map<String, Object> processScheduleExcel(MultipartFile file) throws IOException {
        log.info("Processing schedule Excel file: {}", file.getOriginalFilename());

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<SemesterSchedule> schedules = new ArrayList<>();
            int rowCount = 0;

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header
                if (isRowEmpty(row)) continue;

                SemesterSchedule schedule = new SemesterSchedule();
                schedule.setAcademicYear(getCellStringValue(row.getCell(0)));

                try {
                    schedule.setSemester((int) getCellNumericValue(row.getCell(1)));
                } catch (Exception e) {
                    schedule.setSemester(1);
                }

                schedule.setSubjectCode(getCellStringValue(row.getCell(2)));
                schedule.setSubjectName(getCellStringValue(row.getCell(3)));
                schedule.setScheduleGroup(getCellStringValue(row.getCell(4)));

                try {
                    schedule.setMaxStudents((int) getCellNumericValue(row.getCell(5)));
                } catch (Exception e) {
                    schedule.setMaxStudents(50);
                }

                schedules.add(schedule);
                rowCount++;
            }

            scheduleRepository.saveAll(schedules);

            Map<String, Object> result = new HashMap<>();
            result.put("totalSchedules", schedules.size());
            result.put("processedRows", rowCount);
            result.put("fileName", file.getOriginalFilename());
            result.put("message", "Schedule file processed successfully");

            log.info("Processed {} schedule entries", schedules.size());
            return result;

        } catch (Exception e) {
            log.error("Error processing schedule Excel file: {}", e.getMessage(), e);
            throw new IOException("Failed to process schedule file: " + e.getMessage());
        }
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // Remove decimal if integer
                double num = cell.getNumericCellValue();
                if (num == (int) num) {
                    return String.valueOf((int) num);
                }
                return String.valueOf(num);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return "";
                    }
                }
            default:
                return "";
        }
    }

    private double getCellNumericValue(Cell cell) {
        if (cell == null) return 0;

        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return 0;
                }
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (Exception e) {
                    return 0;
                }
            default:
                return 0;
        }
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;

        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}