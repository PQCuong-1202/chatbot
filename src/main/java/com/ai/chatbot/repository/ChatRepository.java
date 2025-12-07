// File: src/main/java/com/ai/chatbot/repository/ChatRepository.java
package com.ai.chatbot.repository;

import com.ai.chatbot.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}