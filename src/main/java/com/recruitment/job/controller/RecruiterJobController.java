package com.recruitment.job.controller;

import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.dto.CreateJobRequest;
import com.recruitment.job.service.JobService;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.recruitment.job.entity.JobStatus;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterJobController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private JobService jobService;

    private Recruiter getCurrentRecruiter() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Authenticated user not found"));
        return recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Recruiter profile not found"));
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> postJob(@Valid @RequestBody CreateJobRequest request) {
        try {
            Recruiter recruiter = getCurrentRecruiter();
            JobOffer savedJob = jobService.createJobOffer(recruiter, request);
            return ResponseEntity.ok(savedJob);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> getJobs() {
        try {
            Recruiter recruiter = getCurrentRecruiter();
            List<JobOffer> jobs = jobService.getRecruiterJobs(recruiter.getCompany().getId());
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/jobs/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @Valid @RequestBody CreateJobRequest request) {
        try {
            Recruiter recruiter = getCurrentRecruiter();
            JobOffer updated = jobService.updateJobOffer(id, recruiter, request);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/jobs/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> updateJobStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String statusStr = request.get("status");
            if (statusStr == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Error: status field is required"));
            }
            JobStatus status = JobStatus.valueOf(statusStr.toUpperCase());
            Recruiter recruiter = getCurrentRecruiter();
            JobOffer updated = jobService.toggleJobStatus(id, recruiter, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Invalid status value"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/jobs/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        try {
            Recruiter recruiter = getCurrentRecruiter();
            jobService.deleteJobOffer(id, recruiter);
            return ResponseEntity.ok(Map.of("message", "Job offer successfully deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
