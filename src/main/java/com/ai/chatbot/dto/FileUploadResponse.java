// File: src/main/java/com/ai/chatbot/dto/FileUploadResponse.java
package com.ai.chatbot.dto;

import lombok.Data;

@Data
public class FileUploadResponse {
    private String fileName;
    private String fileType;
    private long size;
    private String message;
    private Object data;
}