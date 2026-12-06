package com.recruitment.job.service;

import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.job.dto.CreateJobRequest;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobOfferRepository jobOfferRepository;

    @Mock
    private GeminiAiService geminiService;

    @Mock
    private VectorStoreService vectorStoreService;

    @InjectMocks
    private JobService jobService;

    private Recruiter recruiter;
    private Company company;
    private JobOffer jobOffer;
    private CreateJobRequest request;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setId(1L);
        company.setName("Test Company");

        recruiter = new Recruiter();
        recruiter.setId(1L);
        recruiter.setCompany(company);

        jobOffer = new JobOffer();
        jobOffer.setId(10L);
        jobOffer.setCompany(company);
        jobOffer.setTitle("Java Developer");
        jobOffer.setDescription("Develop Java applications");
        jobOffer.setRequiredSkills("Java, Spring");
        jobOffer.setLocation("Paris");
        jobOffer.setContractType("CDI");
        jobOffer.setStatus(JobStatus.ACTIVE);

        request = new CreateJobRequest();
        request.setTitle("Senior Java Developer");
        request.setDescription("Develop Java applications");
        request.setRequiredSkills("Java, Spring, Hibernate");
        request.setLocation("Paris");
        request.setContractType("CDI");
    }

    @Test
    void updateJobOffer_success_contentChanged() {
        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);
        when(geminiService.getEmbedding(anyString())).thenReturn(new float[]{0.1f, 0.2f});

        JobOffer result = jobService.updateJobOffer(10L, recruiter, request);

        assertNotNull(result);
        assertEquals("Senior Java Developer", result.getTitle());
        verify(geminiService).getEmbedding(contains("Senior Java Developer"));
        verify(vectorStoreService).saveJobOfferVector(eq(10L), eq(1L), any());
    }

    @Test
    void updateJobOffer_success_noContentChange() {
        request.setTitle("Java Developer");
        request.setDescription("Develop Java applications");
        request.setRequiredSkills("Java, Spring");
        request.setLocation("Marseille"); // non-embedded field changed

        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobService.updateJobOffer(10L, recruiter, request);

        assertNotNull(result);
        assertEquals("Marseille", result.getLocation());
        verify(geminiService, never()).getEmbedding(anyString());
        verify(vectorStoreService, never()).saveJobOfferVector(anyLong(), anyLong(), any());
    }

    @Test
    void updateJobOffer_unauthorized() {
        Company otherCompany = new Company();
        otherCompany.setId(2L);
        Recruiter otherRecruiter = new Recruiter();
        otherRecruiter.setCompany(otherCompany);

        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));

        assertThrows(RuntimeException.class, () -> jobService.updateJobOffer(10L, otherRecruiter, request));
        verify(jobOfferRepository, never()).save(any());
    }

    @Test
    void toggleJobStatus_closed() {
        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobService.toggleJobStatus(10L, recruiter, JobStatus.CLOSED);

        assertNotNull(result);
        assertEquals(JobStatus.CLOSED, result.getStatus());
        verify(vectorStoreService).deleteJobOfferVector(10L);
        verify(geminiService, never()).getEmbedding(anyString());
    }

    @Test
    void toggleJobStatus_active() {
        jobOffer.setStatus(JobStatus.CLOSED);
        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);
        when(geminiService.getEmbedding(anyString())).thenReturn(new float[]{0.1f, 0.2f});

        JobOffer result = jobService.toggleJobStatus(10L, recruiter, JobStatus.ACTIVE);

        assertNotNull(result);
        assertEquals(JobStatus.ACTIVE, result.getStatus());
        verify(vectorStoreService).saveJobOfferVector(eq(10L), eq(1L), any());
    }

    @Test
    void deleteJobOffer_success() {
        when(jobOfferRepository.findById(10L)).thenReturn(Optional.of(jobOffer));

        jobService.deleteJobOffer(10L, recruiter);

        verify(vectorStoreService).deleteJobOfferVector(10L);
        verify(jobOfferRepository).delete(jobOffer);
    }
}
