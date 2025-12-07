// File: src/main/java/com/ai/chatbot/dto/ChatResponse.java
package com.ai.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String message;
    private Date timestamp;

    public ChatResponse(String message) {
        this.message = message;
        this.timestamp = new Date();
    }
}