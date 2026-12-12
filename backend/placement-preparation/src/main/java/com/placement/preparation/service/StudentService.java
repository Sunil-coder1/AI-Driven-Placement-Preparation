package com.placement.preparation.service;

import com.placement.preparation.ats.service.EmailService;
import com.placement.preparation.dto.AuthResponse;
import com.placement.preparation.dto.LoginResponse;
import com.placement.preparation.entity.PasswordResetToken;
import com.placement.preparation.entity.Student;
import com.placement.preparation.exception.EmailAlreadyExistsException;
import com.placement.preparation.exception.InvalidCredentialsException;
import com.placement.preparation.repository.PasswordResetTokenRepository;
import com.placement.preparation.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService,
            PasswordResetTokenRepository passwordResetTokenRepository) {

        this.studentRepository = studentRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    public LoginResponse saveStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        student.setPassword(
                passwordEncoder.encode(student.getPassword())
        );

        Student savedStudent = studentRepository.save(student);

        return new LoginResponse(
                savedStudent.getId(),
                savedStudent.getName(),
                savedStudent.getEmail(),
                savedStudent.getCollege(),
                savedStudent.getBranch(),
                savedStudent.getCgpa(),
                savedStudent.getGraduationYear(),
                savedStudent.getPhone(),
                savedStudent.getRole()
        );
    }

    public LoginResponse registerStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        student.setPassword(
                passwordEncoder.encode(student.getPassword())
        );

        student.setRole("STUDENT");
        student.setName("Student");

        Student savedStudent = studentRepository.save(student);

        try {

            emailService.sendAccountCreatedEmail(
                    savedStudent.getEmail(),
                    savedStudent.getName()
            );

        } catch (Exception e) {

            System.err.println(
                    "Account created, but confirmation email could not be sent: "
                            + e.getMessage()
            );
        }

        return new LoginResponse(
                savedStudent.getId(),
                savedStudent.getName(),
                savedStudent.getEmail(),
                savedStudent.getCollege(),
                savedStudent.getBranch(),
                savedStudent.getCgpa(),
                savedStudent.getGraduationYear(),
                savedStudent.getPhone(),
                savedStudent.getRole()
        );
    }

    public AuthResponse loginStudent(
            String email,
            String password) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        ));

        if (!passwordEncoder.matches(
                password,
                student.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(
                student.getEmail(),
                student.getRole()
        );

        return new AuthResponse(
                token,
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getRole()
        );
    }

    public LoginResponse getStudentProfile(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"
                        ));

        return new LoginResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getCollege(),
                student.getBranch(),
                student.getCgpa(),
                student.getGraduationYear(),
                student.getPhone(),
                student.getRole()
        );
    }

    @Transactional
    public void forgotPassword(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "If the email is registered, a password reset link has been sent."
                        ));

        passwordResetTokenRepository.deleteByEmail(email);

        String token = UUID.randomUUID().toString();

        LocalDateTime expiryDate =
                LocalDateTime.now().plusMinutes(30);

        PasswordResetToken resetToken =
                new PasswordResetToken(
                        token,
                        student.getEmail(),
                        expiryDate
                );

        passwordResetTokenRepository.save(resetToken);

        String resetLink =
                "http://10.226.27.197:5173/reset-password?token="
                        + token;

        try {

            emailService.sendPasswordResetEmail(
                    student.getEmail(),
                    student.getName(),
                    resetLink
            );

        } catch (Exception e) {

            System.err.println(
                    "PASSWORD RESET EMAIL ERROR: "
                            + e.getMessage()
            );

            e.printStackTrace();

            passwordResetTokenRepository.deleteByEmail(email);

            throw new RuntimeException(
                    "Unable to send password reset email: "
                            + e.getMessage()
            );
        }
    }

    @Transactional
    public void resetPassword(
            String token,
            String newPassword) {

        PasswordResetToken resetToken =
                passwordResetTokenRepository.findByToken(token)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid or expired reset link."
                                ));

        if (resetToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            passwordResetTokenRepository.delete(resetToken);

            throw new RuntimeException(
                    "Invalid or expired reset link."
            );
        }

        Student student =
                studentRepository.findByEmail(
                        resetToken.getEmail()
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Invalid or expired reset link."
                        ));

        student.setPassword(
                passwordEncoder.encode(newPassword)
        );

        studentRepository.save(student);

        passwordResetTokenRepository.delete(resetToken);
    }
}