package com.recruitment.dashboard.service;

import com.recruitment.dashboard.dto.AdminMetricsResponse;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.resume.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@Service
public class DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private JobOfferRepository jobOfferRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private VectorStoreService vectorStoreService;

    @Autowired
    private GeminiAiService geminiService;

    public AdminMetricsResponse getMetrics() {
        long totalCandidates = candidateRepository.count();
        long totalRecruiters = recruiterRepository.count();
        
        long activeJobs = jobOfferRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.ACTIVE)
                .count();
                
        List<Application> allApps = applicationRepository.findAll();
        long totalApplications = allApps.size();

        double avgScore = 0.0;
        if (!allApps.isEmpty()) {
            avgScore = allApps.stream()
                    .mapToDouble(app -> app.getMatchingScore() != null ? app.getMatchingScore() : 0.0)
                    .average()
                    .orElse(0.0);
        }

        AdminMetricsResponse response = new AdminMetricsResponse();
        response.setTotalCandidates(totalCandidates);
        response.setTotalRecruiters(totalRecruiters);
        response.setActiveJobPostings(activeJobs);
        response.setTotalApplications(totalApplications);
        response.setAiMatchingEfficiency(Math.round(avgScore * 100.0) / 100.0);

        return response;
    }

    public List<Map<String, Object>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (User u : users) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("email", u.getEmail());
            map.put("role", u.getRole().name());
            map.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : "");
            
            String name = "";
            if (u.getRole() == Role.CANDIDATE) {
                Optional<Candidate> cOpt = candidateRepository.findByUserId(u.getId());
                if (cOpt.isPresent()) {
                    Candidate c = cOpt.get();
                    name = c.getFirstName() + " " + c.getLastName();
                } else {
                    name = "Candidate Profile Pending";
                }
            } else if (u.getRole() == Role.RECRUITER) {
                Optional<Recruiter> rOpt = recruiterRepository.findByUserId(u.getId());
                if (rOpt.isPresent()) {
                    Recruiter r = rOpt.get();
                    if (r.getCompany() != null) {
                        name = r.getCompany().getName();
                    } else {
                        name = "Recruiter (No Company)";
                    }
                } else {
                    name = "Recruiter Profile Pending";
                }
            } else if (u.getRole() == Role.ADMINISTRATOR) {
                name = "System Administrator";
            }
            
            map.put("name", name);
            result.add(map);
        }
        
        return result;
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: User not found"));

        if (user.getRole() == Role.CANDIDATE) {
            candidateRepository.findByUserId(id)
                    .ifPresent(candidateRepository::delete);
        } else if (user.getRole() == Role.RECRUITER) {
            recruiterRepository.findByUserId(id)
                    .ifPresent(recruiterRepository::delete);
        }

        userRepository.delete(user);
    }

    public List<JobOffer> getAllJobs() {
        return jobOfferRepository.findAll();
    }

    @Transactional
    public JobOffer toggleJobStatusAdmin(Long id, JobStatus status) {
        JobOffer jobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        jobOffer.setStatus(status);
        JobOffer updatedJob = jobOfferRepository.save(jobOffer);

        if (status == JobStatus.CLOSED) {
            vectorStoreService.deleteJobOfferVector(id);
        } else if (status == JobStatus.ACTIVE) {
            String textToEmbed = updatedJob.getTitle() + " " + updatedJob.getDescription() + " " + updatedJob.getRequiredSkills();
            float[] embedding = geminiService.getEmbedding(textToEmbed);
            vectorStoreService.saveJobOfferVector(updatedJob.getId(), updatedJob.getCompany().getId(), embedding);
        }

        return updatedJob;
    }

    @Transactional
    public void deleteJobAdmin(Long id) {
        JobOffer jobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        vectorStoreService.deleteJobOfferVector(id);
        jobOfferRepository.delete(jobOffer);
    }

    public Map<String, Object> getUserProfileAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("email", user.getEmail());
        result.put("role", user.getRole().name());
        result.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");

        if (user.getRole() == Role.CANDIDATE) {
            candidateRepository.findByUserId(userId).ifPresent(c -> {
                result.put("candidateId", c.getId());
                result.put("firstName", c.getFirstName());
                result.put("lastName", c.getLastName());
                result.put("phone", c.getPhone());
                result.put("skills", c.getSkills());
                result.put("experienceSummary", c.getExperienceSummary());
                
                resumeRepository.findByCandidateId(c.getId()).ifPresent(r -> {
                    result.put("resumeId", r.getId());
                    result.put("resumeFilePath", r.getFilePath());
                });
            });
        } else if (user.getRole() == Role.RECRUITER) {
            recruiterRepository.findByUserId(userId).ifPresent(r -> {
                if (r.getCompany() != null) {
                    Company comp = r.getCompany();
                    result.put("companyName", comp.getName());
                    result.put("companySector", comp.getSector());
                    result.put("companyLocation", comp.getLocation());
                    result.put("companyWebsite", comp.getWebsite());
                    result.put("companyDescription", comp.getDescription());
                }
            });
        }

        return result;
    }
}
