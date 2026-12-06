package com.recruitment.account.service;

import com.recruitment.account.dto.ProfileUpdateRequest;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.common.ResourceNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateService {

    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;

    public CandidateService(UserRepository userRepository, CandidateRepository candidateRepository) {
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
    }

    public Candidate getCurrentCandidate() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
        return candidateRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    public Candidate getProfile() {
        return getCurrentCandidate();
    }

    @Transactional
    public Candidate updateProfile(ProfileUpdateRequest request) {
        Candidate candidate = getCurrentCandidate();
        candidate.setFirstName(request.getFirstName());
        candidate.setLastName(request.getLastName());
        candidate.setPhone(request.getPhone());
        candidate.setExperienceSummary(request.getExperienceSummary());
        if (request.getSkills() != null) {
            candidate.setSkills(request.getSkills());
        }
        return candidateRepository.save(candidate);
    }

    @Transactional
    public Candidate updateSkills(String skillsJson) {
        Candidate candidate = getCurrentCandidate();
        candidate.setSkills(skillsJson);
        return candidateRepository.save(candidate);
    }

    public Candidate getCandidateById(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id " + id));
    }
}
