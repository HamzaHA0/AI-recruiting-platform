package com.recruitment.application.controller;

import com.recruitment.application.entity.Application;
import com.recruitment.application.service.ApplicationService;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private ApplicationService applicationService;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Authenticated user not found"));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> applyToJob(@RequestParam Long jobId) {
        try {
            User user = getCurrentUser();
            Candidate candidate = candidateRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Error: Candidate profile not found"));

            Application application = applicationService.applyToJob(candidate, jobId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> getMyApplications() {
        try {
            User user = getCurrentUser();
            Candidate candidate = candidateRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Error: Candidate profile not found"));
            
            List<Application> apps = applicationService.getCandidateApplications(candidate.getId());
            return ResponseEntity.ok(apps);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> getJobApplications(@PathVariable Long jobId) {
        try {
            User user = getCurrentUser();
            Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Error: Recruiter profile not found"));

            List<Application> apps = applicationService.getJobApplications(recruiter, jobId);
            return ResponseEntity.ok(apps);
        } catch (Exception e) {
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String statusStr = request.get("status");
            if (statusStr == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Error: Status field cannot be null"));
            }

            User user = getCurrentUser();
            Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Error: Recruiter profile not found"));

            Application updated = applicationService.updateApplicationStatus(recruiter, id, statusStr);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
