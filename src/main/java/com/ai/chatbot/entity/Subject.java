// File: src/main/java/com/ai/chatbot/entity/Subject.java
package com.ai.chatbot.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subjects")
@Data
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(name = "subject_code")
    private String subjectCode;

    @Column(name = "subject_name")
    private String subjectName;

    private Integer credits;
    private Integer semester;

    @Enumerated(EnumType.STRING)
    @Column(name = "subject_type")
    private SubjectType subjectType;

    private String prerequisite;

    @Enumerated(EnumType.STRING)
    private SubjectStatus status;

    public enum SubjectType {
        BẮT_BUỘC, TỰ_CHỌN
    }

    public enum SubjectStatus {
        ĐÃ_HỌC, CHƯA_HỌC
    }
}