package com.recruitment.job.service;

import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.job.dto.CreateJobRequest;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobService {

    @Autowired
    private JobOfferRepository jobOfferRepository;

    @Autowired
    private GeminiAiService geminiService;

    @Autowired
    private VectorStoreService vectorStoreService;

    public List<JobOffer> getActiveJobs(String keyword, String location, String contractType) {
        List<JobOffer> all = jobOfferRepository.findAll().stream()
                .filter(j -> j.getStatus() == JobStatus.ACTIVE)
                .collect(Collectors.toList());

        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.toLowerCase();
            all = all.stream()
                    .filter(j -> j.getTitle().toLowerCase().contains(kw)
                              || j.getDescription().toLowerCase().contains(kw)
                              || (j.getRequiredSkills() != null && j.getRequiredSkills().toLowerCase().contains(kw))
                              || j.getCompany().getName().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        if (location != null && !location.isBlank()) {
            String loc = location.toLowerCase();
            all = all.stream()
                    .filter(j -> j.getLocation() != null && j.getLocation().toLowerCase().contains(loc))
                    .collect(Collectors.toList());
        }

        if (contractType != null && !contractType.isBlank() && !contractType.equals("All")) {
            all = all.stream()
                    .filter(j -> contractType.equalsIgnoreCase(j.getContractType()))
                    .collect(Collectors.toList());
        }

        return all;
    }

    public Optional<JobOffer> getJobDetail(Long id) {
        return jobOfferRepository.findById(id)
                .filter(j -> j.getStatus() == JobStatus.ACTIVE);
    }

    public List<JobOffer> getRecruiterJobs(Long companyId) {
        return jobOfferRepository.findByCompanyId(companyId);
    }

    @Transactional
    public JobOffer createJobOffer(Recruiter recruiter, CreateJobRequest request) {
        Company company = recruiter.getCompany();

        JobOffer jobOffer = new JobOffer();
        jobOffer.setCompany(company);
        jobOffer.setTitle(request.getTitle());
        jobOffer.setDescription(request.getDescription());
        jobOffer.setRequiredSkills(request.getRequiredSkills());
        jobOffer.setLocation(request.getLocation());
        jobOffer.setContractType(request.getContractType());
        jobOffer.setStatus(JobStatus.ACTIVE);

        JobOffer savedJob = jobOfferRepository.save(jobOffer);

        // Generate Embedding for the job posting content
        String textToEmbed = savedJob.getTitle() + " " + savedJob.getDescription() + " " + savedJob.getRequiredSkills();
        float[] embedding = geminiService.getEmbedding(textToEmbed);

        // Save vector to job_offer_collection
        vectorStoreService.saveJobOfferVector(savedJob.getId(), company.getId(), embedding);

        return savedJob;
    }

    @Transactional
    public JobOffer updateJobOffer(Long id, Recruiter recruiter, CreateJobRequest request) {
        JobOffer jobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        if (!jobOffer.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new RuntimeException("Error: Unauthorized to modify this job offer");
        }

        String oldTitle = jobOffer.getTitle();
        String oldDescription = jobOffer.getDescription();
        String oldSkills = jobOffer.getRequiredSkills();

        jobOffer.setTitle(request.getTitle());
        jobOffer.setDescription(request.getDescription());
        jobOffer.setRequiredSkills(request.getRequiredSkills());
        jobOffer.setLocation(request.getLocation());
        jobOffer.setContractType(request.getContractType());

        JobOffer updatedJob = jobOfferRepository.save(jobOffer);

        boolean textChanged = !Objects.equals(oldTitle, request.getTitle()) ||
                             !Objects.equals(oldDescription, request.getDescription()) ||
                             !Objects.equals(oldSkills, request.getRequiredSkills());

        if (textChanged && updatedJob.getStatus() == JobStatus.ACTIVE) {
            String textToEmbed = updatedJob.getTitle() + " " + updatedJob.getDescription() + " " + updatedJob.getRequiredSkills();
            float[] embedding = geminiService.getEmbedding(textToEmbed);
            vectorStoreService.saveJobOfferVector(updatedJob.getId(), recruiter.getCompany().getId(), embedding);
        }

        return updatedJob;
    }

    @Transactional
    public JobOffer toggleJobStatus(Long id, Recruiter recruiter, JobStatus status) {
        JobOffer jobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        if (!jobOffer.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new RuntimeException("Error: Unauthorized to modify this job offer");
        }

        jobOffer.setStatus(status);
        JobOffer updatedJob = jobOfferRepository.save(jobOffer);

        if (status == JobStatus.CLOSED) {
            vectorStoreService.deleteJobOfferVector(id);
        } else if (status == JobStatus.ACTIVE) {
            String textToEmbed = updatedJob.getTitle() + " " + updatedJob.getDescription() + " " + updatedJob.getRequiredSkills();
            float[] embedding = geminiService.getEmbedding(textToEmbed);
            vectorStoreService.saveJobOfferVector(updatedJob.getId(), recruiter.getCompany().getId(), embedding);
        }

        return updatedJob;
    }

    @Transactional
    public void deleteJobOffer(Long id, Recruiter recruiter) {
        JobOffer jobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));

        if (!jobOffer.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new RuntimeException("Error: Unauthorized to delete this job offer");
        }

        vectorStoreService.deleteJobOfferVector(id);
        jobOfferRepository.delete(jobOffer);
    }
}
