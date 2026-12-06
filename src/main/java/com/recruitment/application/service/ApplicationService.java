package com.recruitment.application.service;

import com.recruitment.application.entity.Application;
import com.recruitment.application.entity.ApplicationStatus;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.common.util.MathUtils;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.ai.service.VectorStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private JobOfferRepository jobOfferRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private VectorStoreService vectorStoreService;

    @Transactional
    public Application applyToJob(Candidate candidate, Long jobId) {
        JobOffer job = jobOfferRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        if (applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), jobId)) {
            throw new RuntimeException("Error: You have already applied to this job!");
        }

        // Fetch candidate resume vector and job vector to calculate score
        float[] candidateEmbedding = vectorStoreService.getResumeVector(candidate.getId());
        float[] jobEmbedding = vectorStoreService.getJobOfferVector(jobId);

        float score = 0.0f;
        if (candidateEmbedding != null && jobEmbedding != null) {
            float rawScore = MathUtils.cosineSimilarity(candidateEmbedding, jobEmbedding);
            // Convert cosine similarity (usually 0.0 to 1.0 for positive vectors) to percentage
            score = Math.max(0.0f, Math.min(1.0f, rawScore)) * 100.0f;
        } else {
            throw new RuntimeException("Error: You must upload a resume before applying to a job post.");
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setMatchingScore(score);
        application.setStatus(ApplicationStatus.PENDING);

        return applicationRepository.save(application);
    }

    public List<Application> getCandidateApplications(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    public List<Application> getJobApplications(Recruiter recruiter, Long jobId) {
        JobOffer job = jobOfferRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        // Verify company ownership
        if (!job.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new RuntimeException("Error: Unauthorized access to other company's job applications");
        }

        return applicationRepository.findByJobId(jobId);
    }

    @Transactional
    public Application updateApplicationStatus(Recruiter recruiter, Long applicationId, String statusStr) {
        ApplicationStatus status;
        try {
            status = ApplicationStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Error: Invalid status value. Supported: PENDING, ACCEPTED, REJECTED, INTERVIEW");
        }

        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Error: Application not found"));

        // Verify company ownership of the job
        if (!app.getJob().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new RuntimeException("Error: Unauthorized status change");
        }

        app.setStatus(status);
        return applicationRepository.save(app);
    }
}
