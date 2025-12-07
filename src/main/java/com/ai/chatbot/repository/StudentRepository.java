// File: src/main/java/com/ai/chatbot/repository/StudentRepository.java
package com.ai.chatbot.repository;

import com.ai.chatbot.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Student findByStudentCode(String studentCode);
}