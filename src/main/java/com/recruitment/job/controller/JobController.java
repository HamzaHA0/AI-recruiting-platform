package com.recruitment.job.controller;

import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.service.JobService;
import com.recruitment.job.dto.JobSummaryResponse;
import com.recruitment.job.dto.JobDetailResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @GetMapping
    public ResponseEntity<?> listJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String contractType) {
        try {
            List<JobOffer> activeJobs = jobService.getActiveJobs(keyword, location, contractType);
            List<JobSummaryResponse> result = activeJobs.stream()
                    .map(JobSummaryResponse::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getJobDetail(@PathVariable Long id) {
        try {
            Optional<JobOffer> jobOpt = jobService.getJobDetail(id);
            if (jobOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(JobDetailResponse.from(jobOpt.get()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
