// File: src/main/java/com/ai/chatbot/service/StudentService.java
package com.ai.chatbot.service;

import com.ai.chatbot.entity.Student;
import com.ai.chatbot.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Student createStudent(Student student) {
        if (student.getStudentCode() == null || student.getStudentCode().isEmpty()) {
            throw new IllegalArgumentException("Student code is required");
        }

        // Check if student code already exists
        Student existing = studentRepository.findByStudentCode(student.getStudentCode());
        if (existing != null) {
            throw new IllegalArgumentException("Student code already exists: " + student.getStudentCode());
        }

        return studentRepository.save(student);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
    }

    public Student getStudentByCode(String code) {
        Student student = studentRepository.findByStudentCode(code);
        if (student == null) {
            throw new IllegalArgumentException("Student not found with code: " + code);
        }
        return student;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student updateStudent(Long id, Student studentDetails) {
        Student student = getStudentById(id);

        if (studentDetails.getFullName() != null) {
            student.setFullName(studentDetails.getFullName());
        }
        if (studentDetails.getMajor() != null) {
            student.setMajor(studentDetails.getMajor());
        }
        if (studentDetails.getCourse() != null) {
            student.setCourse(studentDetails.getCourse());
        }
        if (studentDetails.getCurrentSemester() != null) {
            student.setCurrentSemester(studentDetails.getCurrentSemester());
        }

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
}