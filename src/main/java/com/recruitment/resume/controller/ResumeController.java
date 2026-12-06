package com.recruitment.resume.controller;

import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import com.recruitment.resume.service.ResumeService;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidates")
public class ResumeController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private ResumeRepository resumeRepository;

    private Candidate getCurrentCandidate() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Authenticated user not found"));
        return candidateRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Candidate profile not found"));
    }

    @PostMapping("/upload-resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Error: File is empty"));
            }
            Candidate candidate = getCurrentCandidate();
            Resume resume = resumeService.uploadResume(candidate, file);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Resume uploaded and processed successfully!",
                    "filePath", resume.getFilePath(),
                    "skills", candidate.getSkills()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error uploading resume: " + e.getMessage()));
        }
    }

    @GetMapping("/resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> getResume() {
        try {
            Candidate candidate = getCurrentCandidate();
            Optional<Resume> resumeOpt = resumeRepository.findByCandidateId(candidate.getId());
            if (resumeOpt.isPresent()) {
                Resume r = resumeOpt.get();
                // Simple representation to prevent recursion and keep client payload clean
                return ResponseEntity.ok(Map.of(
                        "hasResume", true,
                        "id", r.getId(),
                        "filePath", r.getFilePath(),
                        "uploadedAt", r.getUploadedAt() != null ? r.getUploadedAt().toString() : ""
                ));
            } else {
                return ResponseEntity.ok(Map.of("hasResume", false));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> deleteResume() {
        try {
            Candidate candidate = getCurrentCandidate();
            resumeService.deleteResume(candidate);
            return ResponseEntity.ok(Map.of("message", "Resume deleted successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{candidateId}/download")
    @PreAuthorize("hasAnyRole('CANDIDATE', 'RECRUITER', 'ADMINISTRATOR')")
    public ResponseEntity<?> downloadResume(@PathVariable Long candidateId) {
        try {
            Candidate candidate = candidateRepository.findById(candidateId)
                    .orElseThrow(() -> new RuntimeException("Error: Candidate not found"));

            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Error: Authenticated user not found"));

            boolean hasAccess = false;
            if (currentUser.getRole() == com.recruitment.account.entity.Role.ADMINISTRATOR) {
                hasAccess = true;
            } else if (currentUser.getRole() == com.recruitment.account.entity.Role.CANDIDATE) {
                Optional<Candidate> currentCandidateOpt = candidateRepository.findByUserId(currentUser.getId());
                if (currentCandidateOpt.isPresent() && currentCandidateOpt.get().getId().equals(candidateId)) {
                    hasAccess = true;
                }
            } else if (currentUser.getRole() == com.recruitment.account.entity.Role.RECRUITER) {
                Optional<Recruiter> currentRecruiterOpt = recruiterRepository.findByUserId(currentUser.getId());
                if (currentRecruiterOpt.isPresent()) {
                    Recruiter recruiter = currentRecruiterOpt.get();
                    List<Application> apps = applicationRepository.findByCandidateId(candidateId);
                    boolean hasAppliedToRecruiterCompany = apps.stream()
                            .anyMatch(app -> app.getJob().getCompany().getId().equals(recruiter.getCompany().getId()));
                    if (hasAppliedToRecruiterCompany) {
                        hasAccess = true;
                    }
                }
            }

            if (!hasAccess) {
                return ResponseEntity.status(403).body(Map.of("message", "Error: Unauthorized to download this CV"));
            }

            Optional<Resume> resumeOpt = resumeRepository.findByCandidateId(candidateId);
            if (resumeOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Error: No resume uploaded for this candidate"));
            }

            Resume resume = resumeOpt.get();
            Path filePath = Paths.get(resume.getFilePath());
            if (!Files.exists(filePath)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Error: Resume file not found on disk"));
            }

            byte[] fileBytes = Files.readAllBytes(filePath);
            String filename = filePath.getFileName().toString();
            String contentType = "application/pdf";
            if (filename.toLowerCase().endsWith(".docx")) {
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            } else if (filename.toLowerCase().endsWith(".txt")) {
                contentType = "text/plain";
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(fileBytes);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error reading file: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
