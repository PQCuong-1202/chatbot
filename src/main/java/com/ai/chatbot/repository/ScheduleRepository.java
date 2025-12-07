// File: src/main/java/com/ai/chatbot/repository/ScheduleRepository.java
package com.ai.chatbot.repository;

import com.ai.chatbot.entity.SemesterSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<SemesterSchedule, Long> {
    List<SemesterSchedule> findBySemester(Integer semester);
}