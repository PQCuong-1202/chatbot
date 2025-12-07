// File: src/main/java/com/ai/chatbot/entity/SemesterSchedule.java
package com.ai.chatbot.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "semester_schedule")
@Data
public class SemesterSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "academic_year")
    private String academicYear;

    private Integer semester;

    @Column(name = "subject_code")
    private String subjectCode;

    @Column(name = "subject_name")
    private String subjectName;

    @Column(name = "schedule_group")
    private String scheduleGroup;

    @Column(name = "max_students")
    private Integer maxStudents;
}