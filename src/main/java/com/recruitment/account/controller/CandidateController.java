package com.recruitment.account.controller;

import com.recruitment.account.dto.ProfileUpdateRequest;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.service.CandidateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Candidate> getProfile() {
        return ResponseEntity.ok(candidateService.getProfile());
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Candidate> updateProfile(@RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(candidateService.updateProfile(request));
    }

    @PutMapping("/skills")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Candidate> updateSkills(@RequestBody Map<String, String> request) {
        String skillsJson = request.get("skills");
        if (skillsJson == null) {
            throw new IllegalArgumentException("'skills' field cannot be null");
        }
        return ResponseEntity.ok(candidateService.updateSkills(skillsJson));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMINISTRATOR')")
    public ResponseEntity<Candidate> getCandidateProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidateById(id));
    }
}
