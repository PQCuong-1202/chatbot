// File: src/main/java/com/ai/chatbot/controller/WebController.java (bổ sung)
package com.ai.chatbot.controller;

import com.ai.chatbot.entity.Student;
import com.ai.chatbot.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final StudentService studentService;

    @GetMapping("/")
    public String home(Model model) {
        try {
            List<Student> students = studentService.getAllStudents();
            model.addAttribute("students", students);
            return "index";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading students: " + e.getMessage());
            return "index";
        }
    }

    @GetMapping("/chat/{studentId}")
    public String chat(@PathVariable Long studentId, Model model) {
        try {
            Student student = studentService.getStudentById(studentId);
            model.addAttribute("student", student);
            return "chat";
        } catch (Exception e) {
            return "redirect:/";
        }
    }

    @GetMapping("/upload/{studentId}")
    public String upload(@PathVariable Long studentId, Model model) {
        try {
            Student student = studentService.getStudentById(studentId);
            model.addAttribute("student", student);
            return "upload";
        } catch (Exception e) {
            return "redirect:/";
        }
    }

    // Thêm endpoint để xem file đã upload
    @GetMapping("/files/{studentId}")
    public String files(@PathVariable Long studentId, Model model) {
        try {
            Student student = studentService.getStudentById(studentId);
            model.addAttribute("student", student);
            return "files";
        } catch (Exception e) {
            return "redirect:/";
        }
    }
}