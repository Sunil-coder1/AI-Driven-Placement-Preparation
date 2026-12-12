package com.placement.preparation.security;

import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.service.JwtService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class GoogleOAuth2SuccessHandler
        extends SimpleUrlAuthenticationSuccessHandler {

    private final StudentRepository studentRepository;
    private final JwtService jwtService;

    public GoogleOAuth2SuccessHandler(
            StudentRepository studentRepository,
            JwtService jwtService) {

        this.studentRepository = studentRepository;
        this.jwtService = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User googleUser =
                (OAuth2User) authentication.getPrincipal();

        String email =
                googleUser.getAttribute("email");

        String name =
                googleUser.getAttribute("name");

        if (email == null || email.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Google account email not available."
            );
            return;
        }

        Student student =
                studentRepository.findByEmail(email)
                        .orElseGet(() -> {

                            Student newStudent =
                                    new Student();

                            newStudent.setName(
                                    name != null
                                            ? name
                                            : "Google User"
                            );

                            newStudent.setEmail(email);

                            newStudent.setPassword(
                                    UUID.randomUUID().toString()
                            );

                            newStudent.setCollege("");
                            newStudent.setBranch("");
                            newStudent.setCgpa(0.0);
                            newStudent.setGraduationYear(2027);
                            newStudent.setPhone("");
                            newStudent.setRole("STUDENT");

                            return studentRepository.save(
                                    newStudent
                            );
                        });

        String token =
                jwtService.generateToken(
                        student.getEmail(),
                        student.getRole()
                );

        String encodedEmail =
                URLEncoder.encode(
                        student.getEmail(),
                        StandardCharsets.UTF_8
                );

        String frontendUrl =
                "http://localhost:5173/"
                        + "?googleToken="
                        + token
                        + "&email="
                        + encodedEmail;

        response.sendRedirect(frontendUrl);
    }
}