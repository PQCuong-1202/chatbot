// File: src/main/java/com/ai/chatbot/ChatbotApplication.java
package com.ai.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class ChatbotApplication {
	public static void main(String[] args) {
		SpringApplication.run(ChatbotApplication.class, args);
		System.out.println("🚀 Chatbot ứng dụng đã khởi động thành công!");
		System.out.println("🌐 Truy cập: http://localhost:8080");
	}
}