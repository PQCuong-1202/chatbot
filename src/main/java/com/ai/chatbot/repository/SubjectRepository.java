// File: src/main/java/com/ai/chatbot/repository/SubjectRepository.java
package com.ai.chatbot.repository;

import com.ai.chatbot.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByStudentId(Long studentId);

    @Query("SELECT s FROM Subject s WHERE s.student.id = :studentId AND s.subjectType = :subjectType")
    List<Subject> findByStudentIdAndSubjectType(@Param("studentId") Long studentId,
                                                @Param("subjectType") Subject.SubjectType subjectType);

    @Query("SELECT s FROM Subject s WHERE s.student.id = :studentId AND s.status = :status")
    List<Subject> findByStudentIdAndStatus(@Param("studentId") Long studentId,
                                           @Param("status") Subject.SubjectStatus status);

    @Query("SELECT s FROM Subject s WHERE s.student.id = :studentId AND s.subjectType = :subjectType AND s.status = :status")
    List<Subject> findByStudentIdAndSubjectTypeAndStatus(@Param("studentId") Long studentId,
                                                         @Param("subjectType") Subject.SubjectType subjectType,
                                                         @Param("status") Subject.SubjectStatus status);
}