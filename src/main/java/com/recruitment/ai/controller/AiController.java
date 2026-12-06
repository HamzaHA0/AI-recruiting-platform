package com.recruitment.ai.controller;

import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.ai.dto.CandidateMatchResponse;
import com.recruitment.ai.dto.JobMatchResponse;
import com.recruitment.ai.dto.VectorMatch;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.repository.CandidateRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final GeminiAiService geminiAiService;
    private final VectorStoreService vectorStoreService;
    private final CandidateRepository candidateRepository;
    private final JobOfferRepository jobOfferRepository;

    public AiController(GeminiAiService geminiAiService, VectorStoreService vectorStoreService,
                        CandidateRepository candidateRepository, JobOfferRepository jobOfferRepository) {
        this.geminiAiService = geminiAiService;
        this.vectorStoreService = vectorStoreService;
        this.candidateRepository = candidateRepository;
        this.jobOfferRepository = jobOfferRepository;
    }

    /**
     * Endpoint to generate text embedding vectors.
     */
    @PostMapping("/embed")
    public ResponseEntity<Map<String, Object>> embedText(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Input text cannot be empty"));
        }
        float[] embedding = geminiAiService.getEmbedding(text);

        Map<String, Object> response = new HashMap<>();
        response.put("embedding", embedding);
        response.put("dimensions", embedding.length);

        return ResponseEntity.ok(response);
    }

    /**
     * Matches a Job Offer to Candidates.
     * Returns Candidate details sorted by matching score.
     */
    @GetMapping("/match/job-to-resumes")
    public ResponseEntity<?> matchJobToResumes(
            @RequestParam Long jobId,
            @RequestParam(defaultValue = "0.60") float threshold) {

        List<VectorMatch> matches = vectorStoreService.matchJobToResumes(jobId, threshold);

        List<CandidateMatchResponse> responseList = matches.stream()
                .map(match -> {
                    Optional<Candidate> candidateOpt = candidateRepository.findById(match.getId());
                    if (candidateOpt.isPresent()) {
                        Candidate c = candidateOpt.get();
                        return new CandidateMatchResponse(
                                c.getId(),
                                c.getFirstName(),
                                c.getLastName(),
                                c.getUser().getEmail(),
                                c.getPhone(),
                                c.getSkills(),
                                c.getExperienceSummary(),
                                match.getScore()
                        );
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }

    /**
     * Matches a Candidate Resume to Job Offers.
     * Returns Job details sorted by matching score.
     */
    @GetMapping("/match/resume-to-jobs")
    public ResponseEntity<?> matchResumeToJobs(
            @RequestParam Long candidateId,
            @RequestParam(defaultValue = "0.60") float threshold) {

        List<VectorMatch> matches = vectorStoreService.matchResumeToJobs(candidateId, threshold);

        List<JobMatchResponse> responseList = matches.stream()
                .map(match -> {
                    Optional<JobOffer> jobOpt = jobOfferRepository.findById(match.getId());
                    if (jobOpt.isPresent()) {
                        JobOffer j = jobOpt.get();
                        return new JobMatchResponse(
                                j.getId(),
                                j.getTitle(),
                                j.getDescription(),
                                j.getRequiredSkills(),
                                j.getLocation(),
                                j.getContractType(),
                                j.getCompany().getName(),
                                match.getScore()
                        );
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }

}
