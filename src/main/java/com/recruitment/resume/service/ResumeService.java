package com.recruitment.resume.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.ai.dto.CandidateProfile;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.common.util.MathUtils;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    private final ResumeRepository resumeRepository;
    private final String uploadDir;
    private final CandidateRepository candidateRepository;
    private final GeminiAiService geminiService;
    private final VectorStoreService vectorStoreService;
    private final ApplicationRepository applicationRepository;

    public ResumeService(ResumeRepository resumeRepository, CandidateRepository candidateRepository,
                         GeminiAiService geminiService, VectorStoreService vectorStoreService,
                         ApplicationRepository applicationRepository,
                         @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.resumeRepository = resumeRepository;
        this.uploadDir = uploadDir;
        this.candidateRepository = candidateRepository;
        this.geminiService = geminiService;
        this.vectorStoreService = vectorStoreService;
        this.applicationRepository = applicationRepository;
    }

    /**
     * Uploads and saves the resume file, extracts content, and starts vectorization.
     */
    @Transactional
    public Resume uploadResume(Candidate candidate, MultipartFile file) throws IOException {
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        // Generate unique filename to avoid collision
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storedFilename = "resume_" + candidate.getId() + "_" + UUID.randomUUID() + fileExtension;
        Path filePath = Paths.get(uploadDir, storedFilename);

        // Copy file to server uploads folder
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // 1. Save or get the Resume metadata record in relational DB
        Optional<Resume> existingResumeOpt = resumeRepository.findByCandidateId(candidate.getId());
        Resume resume = existingResumeOpt.orElseGet(Resume::new);
        resume.setCandidate(candidate);
        resume.setFilePath(filePath.toString());

        // 2. Parse file natively with Gemini
        try {
            // Detect mime-type based on file extension
            String mimeType = "application/pdf";
            if (originalFilename != null && originalFilename.toLowerCase().endsWith(".docx")) {
                mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            } else if (originalFilename != null && originalFilename.toLowerCase().endsWith(".txt")) {
                mimeType = "text/plain";
            }

            // Call Gemini to upload and semantically parse the CV
            CandidateProfile profile = geminiService.parseResumeFile(filePath, mimeType);

            // 3. Update candidate profile and save resume
            Candidate candidateProfile = resume.getCandidate();
            ObjectMapper mapper = new ObjectMapper();
            String skillsJson = mapper.writeValueAsString(profile.getSkills());

            candidateProfile.setSkills(skillsJson);
            if (profile.getExperienceSummary() != null && !profile.getExperienceSummary().trim().isEmpty()) {
                candidateProfile.setExperienceSummary(profile.getExperienceSummary());
            }
            candidateRepository.save(candidateProfile);

            resume.setExtractedText(profile.getExtractedText());
            resume = resumeRepository.save(resume);

            // 4. Generate vector embedding and save to Qdrant
            float[] embedding = geminiService.getEmbedding(skillsJson);
            vectorStoreService.saveResumeVector(candidate.getId(), skillsJson, embedding);

            // 5. Refresh matching scores
            refreshApplicationScores(candidate.getId(), embedding);

        } catch (Exception e) {
            log.error("Failed to parse and upload resume via Gemini GenAI SDK: {}", originalFilename, e);
            throw new RuntimeException("Resume parsing failed: " + e.getMessage(), e);
        }

        return resume;
    }

    /**
     * Recalculates and updates all existing application scores for a candidate.
     */
    @Transactional
    public void refreshApplicationScores(Long candidateId, float[] newResumeEmbedding) {
        List<Application> applications = applicationRepository.findByCandidateId(candidateId);
        if (applications.isEmpty()) return;

        int updated = 0;
        for (Application app : applications) {
            Long jobId = app.getJob().getId();
            float[] jobEmbedding = vectorStoreService.getJobOfferVector(jobId);
            if (jobEmbedding != null) {
                float rawScore = MathUtils.cosineSimilarity(newResumeEmbedding, jobEmbedding);
                float scorePercentage = Math.max(0.0f, Math.min(1.0f, rawScore)) * 100.0f;
                app.setMatchingScore(scorePercentage);
                applicationRepository.save(app);
                updated++;
            }
        }
        log.info("Refreshed {} application score(s) for candidate ID: {}", updated, candidateId);
    }

    /**
     * Deletes candidate's physical resume file, database record, and vector store embedding.
     */
    @Transactional
    public void deleteResume(Candidate candidate) {
        Optional<Resume> resumeOpt = resumeRepository.findByCandidateId(candidate.getId());
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            try {
                Path filePath = Paths.get(resume.getFilePath());
                Files.deleteIfExists(filePath);
                log.info("Deleted physical resume file: {}", filePath);
            } catch (IOException e) {
                log.error("Failed to delete physical resume file for candidate ID: {}", candidate.getId(), e);
            }
            resumeRepository.delete(resume);
            log.info("Deleted database resume metadata for candidate ID: {}", candidate.getId());
        }
        
        // Remove vector embedding from Qdrant
        vectorStoreService.deleteResumeVector(candidate.getId());
        
        // Reset candidate skills to empty array
        candidate.setSkills("[]");
        candidateRepository.save(candidate);
        log.info("Reset skills and deleted vector for candidate ID: {}", candidate.getId());
    }
}
