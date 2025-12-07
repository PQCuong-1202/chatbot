// File: src/main/java/com/ai/chatbot/dto/ChatRequest.java
package com.ai.chatbot.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private Long studentId;
}