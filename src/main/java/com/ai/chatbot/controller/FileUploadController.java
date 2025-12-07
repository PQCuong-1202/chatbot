// File: src/main/java/com/ai/chatbot/controller/FileUploadController.java
package com.ai.chatbot.controller;

import com.ai.chatbot.dto.FileUploadResponse;
import com.ai.chatbot.entity.Student;
import com.ai.chatbot.service.ExcelService;
import com.ai.chatbot.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class FileUploadController {

    private final ExcelService excelService;
    private final StudentService studentService;

    @PostMapping("/student-excel")
    public ResponseEntity<?> uploadStudentExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("studentId") Long studentId) {

        try {
            log.info("Uploading student Excel file: {}, studentId: {}",
                    file.getOriginalFilename(), studentId);

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("File is empty"));
            }

            if (!isExcelFile(file)) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Only Excel files are allowed (.xlsx, .xls)"));
            }

            Student student = studentService.getStudentById(studentId);
            Map<String, Object> result = excelService.processStudentExcel(file, student);

            FileUploadResponse response = new FileUploadResponse();
            response.setFileName(file.getOriginalFilename());
            response.setFileType(file.getContentType());
            response.setSize(file.getSize());
            response.setMessage("Student data processed successfully");
            response.setData(result);

            log.info("Student Excel file processed successfully: {}", file.getOriginalFilename());
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Error processing file: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("Error processing file: " + e.getMessage()));
        }
    }

    @PostMapping("/schedule-excel")
    public ResponseEntity<?> uploadScheduleExcel(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Uploading schedule Excel file: {}", file.getOriginalFilename());

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("File is empty"));
            }

            if (!isExcelFile(file)) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Only Excel files are allowed (.xlsx, .xls)"));
            }

            Map<String, Object> result = excelService.processScheduleExcel(file);

            FileUploadResponse response = new FileUploadResponse();
            response.setFileName(file.getOriginalFilename());
            response.setFileType(file.getContentType());
            response.setSize(file.getSize());
            response.setMessage("Schedule data processed successfully");
            response.setData(result);

            log.info("Schedule Excel file processed successfully: {}", file.getOriginalFilename());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing schedule file: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("Error processing schedule file: " + e.getMessage()));
        }
    }

    @PostMapping("/both-excel")
    public ResponseEntity<?> uploadBothExcelFiles(
            @RequestParam("studentFile") MultipartFile studentFile,
            @RequestParam("scheduleFile") MultipartFile scheduleFile,
            @RequestParam("studentId") Long studentId) {

        try {
            log.info("Uploading both Excel files for studentId: {}", studentId);

            Map<String, Object> response = new HashMap<>();

            // Process student file
            if (!studentFile.isEmpty() && isExcelFile(studentFile)) {
                Student student = studentService.getStudentById(studentId);
                Map<String, Object> studentResult = excelService.processStudentExcel(studentFile, student);
                response.put("studentData", studentResult);
            }

            // Process schedule file
            if (!scheduleFile.isEmpty() && isExcelFile(scheduleFile)) {
                Map<String, Object> scheduleResult = excelService.processScheduleExcel(scheduleFile);
                response.put("scheduleData", scheduleResult);
            }

            response.put("message", "Both files processed successfully");
            response.put("success", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing both files: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("Error processing files: " + e.getMessage()));
        }
    }

    private boolean isExcelFile(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) return false;

        return fileName.toLowerCase().endsWith(".xlsx") ||
                fileName.toLowerCase().endsWith(".xls");
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", new java.util.Date());
        return response;
    }

    // File: src/main/java/com/ai/chatbot/controller/FileUploadController.java (bổ sung)
    @GetMapping("/history/{studentId}")
    public ResponseEntity<?> getUploadHistory(@PathVariable Long studentId) {
        try {
            // Giả lập dữ liệu file đã upload
            // Trong thực tế, bạn cần tạo entity UploadedFile và repository
            List<Map<String, Object>> files = new ArrayList<>();

            Map<String, Object> file1 = new HashMap<>();
            file1.put("id", 1);
            file1.put("fileName", "mon_hoc.xlsx");
            file1.put("original_name", "mon_hoc.xlsx");
            file1.put("file_type", "student");
            file1.put("file_size", 10240);
            file1.put("upload_status", "SUCCESS");
            file1.put("uploaded_at", "2024-01-15 10:30:00");
            files.add(file1);

            Map<String, Object> file2 = new HashMap<>();
            file2.put("id", 2);
            file2.put("fileName", "lich_hoc.xlsx");
            file2.put("original_name", "lich_hoc_ky_3.xlsx");
            file2.put("file_type", "schedule");
            file2.put("file_size", 8192);
            file2.put("upload_status", "SUCCESS");
            file2.put("uploaded_at", "2024-01-15 10:35:00");
            files.add(file2);

            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("Error loading upload history: " + e.getMessage()));
        }
    }
}