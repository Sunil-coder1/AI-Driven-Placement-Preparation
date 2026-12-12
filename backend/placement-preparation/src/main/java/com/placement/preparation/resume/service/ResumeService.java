package com.placement.preparation.resume.service;

import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.repository.ResumeRepository;

import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeTextExtractionService resumeTextExtractionService;

    private final Path uploadDirectory =
            Paths.get("uploads/resumes");

    public ResumeService(
        ResumeRepository resumeRepository,
        ResumeTextExtractionService resumeTextExtractionService) {

    this.resumeRepository = resumeRepository;
    this.resumeTextExtractionService = resumeTextExtractionService;
}

    public Resume uploadResume(Long studentId, MultipartFile file)
        throws IOException, TikaException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume file is required");
        }

        Files.createDirectories(uploadDirectory);

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String storedFileName =
                UUID.randomUUID() + "_" + originalFileName;

        Path filePath = uploadDirectory.resolve(storedFileName);

        Files.copy(file.getInputStream(), filePath);

String extractedText =
        resumeTextExtractionService.extractText(filePath.toString());

Resume resume = new Resume();

resume.setStudentId(studentId);
resume.setFileName(originalFileName);
resume.setFilePath(filePath.toString());
resume.setExtractedText(extractedText);
resume.setUploadedAt(LocalDateTime.now());

return resumeRepository.save(resume);
    }
}