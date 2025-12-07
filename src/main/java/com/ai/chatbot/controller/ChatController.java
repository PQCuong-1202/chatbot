// File: src/main/java/com/ai/chatbot/controller/ChatController.java
package com.ai.chatbot.controller;

import com.ai.chatbot.dto.ChatRequest;
import com.ai.chatbot.dto.ChatResponse;
import com.ai.chatbot.entity.Student;
import com.ai.chatbot.service.ChatService;
import com.ai.chatbot.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final StudentService studentService;

    @PostMapping("/send")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatRequest request) {
        try {
            log.info("Received chat request: studentId={}, message={}",
                    request.getStudentId(), request.getMessage());

            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ChatResponse("Message cannot be empty"));
            }

            if (request.getStudentId() == null) {
                return ResponseEntity.badRequest()
                        .body(new ChatResponse("Student ID is required"));
            }

            Student student = studentService.getStudentById(request.getStudentId());
            String response = chatService.processQuery(request.getMessage(), student);

            ChatResponse chatResponse = ChatResponse.builder()
                    .message(response)
                    .timestamp(new java.util.Date())
                    .build();

            return ResponseEntity.ok(chatResponse);

        } catch (IllegalArgumentException e) {
            log.error("Invalid request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ChatResponse("Error: " + e.getMessage()));
        } catch (Exception e) {
            log.error("Error processing chat request: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(new ChatResponse("An error occurred while processing your request. Please try again."));
        }
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<?> getChatHistory(@PathVariable Long studentId) {
        try {
            Student student = studentService.getStudentById(studentId);
            // You can implement history retrieval if needed
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponse("Error: " + e.getMessage()));
        }
    }
}