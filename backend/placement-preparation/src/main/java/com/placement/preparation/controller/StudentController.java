package com.placement.preparation.controller;

import com.placement.preparation.dto.AuthResponse;
import com.placement.preparation.dto.LoginRequest;
import com.placement.preparation.dto.LoginResponse;
import com.placement.preparation.entity.Student;
import com.placement.preparation.dto.ResetPasswordRequest;
import com.placement.preparation.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/")
    public String home() {
        return "AI Placement Preparation Backend is Running!";
    }

    @PostMapping
    public LoginResponse createStudent(@Valid @RequestBody Student student) {
        return studentService.saveStudent(student);
    }

    @PostMapping("/register")
    public LoginResponse registerStudent(@Valid @RequestBody Student student) {
        return studentService.registerStudent(student);
    }

    @PostMapping("/login")
    public AuthResponse loginStudent(@Valid @RequestBody LoginRequest loginRequest) {
        return studentService.loginStudent(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );
    }
    @PostMapping("/forgot-password")
public String forgotPassword(
        @RequestParam String email) {

    studentService.forgotPassword(email);

    return "If the email is registered, a password reset link has been sent.";
}
@PostMapping("/reset-password")
public String resetPassword(
        @RequestBody ResetPasswordRequest request) {

    studentService.resetPassword(
            request.getToken(),
            request.getPassword()
    );

    return "Password reset successfully.";
}

    @GetMapping("/profile")
    public LoginResponse profile() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return studentService.getStudentProfile(email);
    }
}