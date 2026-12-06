package com.recruitment.dashboard.service;

import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.dashboard.dto.AdminMetricsResponse;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private RecruiterRepository recruiterRepository;

    @Mock
    private JobOfferRepository jobOfferRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private GeminiAiService geminiService;

    @InjectMocks
    private DashboardService dashboardService;

    private User candidateUser;
    private User recruiterUser;
    private Candidate candidate;
    private Recruiter recruiter;
    private JobOffer jobOffer;

    @BeforeEach
    void setUp() {
        candidateUser = new User();
        candidateUser.setId(1L);
        candidateUser.setEmail("candidate@test.com");
        candidateUser.setRole(Role.CANDIDATE);
        candidateUser.setCreatedAt(LocalDateTime.now());

        recruiterUser = new User();
        recruiterUser.setId(2L);
        recruiterUser.setEmail("recruiter@test.com");
        recruiterUser.setRole(Role.RECRUITER);
        recruiterUser.setCreatedAt(LocalDateTime.now());

        candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(candidateUser);
        candidate.setFirstName("John");
        candidate.setLastName("Doe");
        candidate.setPhone("+123456789");
        candidate.setSkills("[\"Java\"]");
        candidate.setExperienceSummary("5 years");

        Company company = new Company();
        company.setId(100L);
        company.setName("Test Company");
        company.setSector("IT");
        company.setLocation("Paris");
        company.setWebsite("https://test.com");
        company.setDescription("IT description");

        recruiter = new Recruiter();
        recruiter.setId(20L);
        recruiter.setUser(recruiterUser);
        recruiter.setCompany(company);

        jobOffer = new JobOffer();
        jobOffer.setId(1000L);
        jobOffer.setTitle("Java Dev");
        jobOffer.setDescription("Dev jobs");
        jobOffer.setRequiredSkills("Java");
        jobOffer.setCompany(company);
        jobOffer.setStatus(JobStatus.ACTIVE);
    }

    @Test
    void getMetrics_success() {
        when(candidateRepository.count()).thenReturn(5L);
        when(recruiterRepository.count()).thenReturn(2L);
        when(jobOfferRepository.findAll()).thenReturn(Collections.singletonList(jobOffer));

        Application application = new Application();
        application.setMatchingScore(85.0f);
        when(applicationRepository.findAll()).thenReturn(Collections.singletonList(application));

        AdminMetricsResponse response = dashboardService.getMetrics();

        assertNotNull(response);
        assertEquals(5L, response.getTotalCandidates());
        assertEquals(2L, response.getTotalRecruiters());
        assertEquals(1L, response.getActiveJobPostings());
        assertEquals(1L, response.getTotalApplications());
        assertEquals(85.0, response.getAiMatchingEfficiency());
    }

    @Test
    void getAllUsers_success() {
        when(userRepository.findAll()).thenReturn(List.of(candidateUser, recruiterUser));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));

        List<Map<String, Object>> result = dashboardService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).get("name"));
        assertEquals("Test Company", result.get(1).get("name"));
        verify(userRepository).findAll();
    }

    @Test
    void deleteUser_candidate_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(candidateUser));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));

        dashboardService.deleteUser(1L);

        verify(candidateRepository).delete(candidate);
        verify(userRepository).delete(candidateUser);
    }

    @Test
    void deleteUser_recruiter_success() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));

        dashboardService.deleteUser(2L);

        verify(recruiterRepository).delete(recruiter);
        verify(userRepository).delete(recruiterUser);
    }

    @Test
    void toggleJobStatusAdmin_toClosed_deletesVector() {
        when(jobOfferRepository.findById(1000L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenAnswer(i -> i.getArgument(0));

        JobOffer result = dashboardService.toggleJobStatusAdmin(1000L, JobStatus.CLOSED);

        assertEquals(JobStatus.CLOSED, result.getStatus());
        verify(vectorStoreService).deleteJobOfferVector(1000L);
        verify(vectorStoreService, never()).saveJobOfferVector(anyLong(), anyLong(), any());
    }

    @Test
    void toggleJobStatusAdmin_toActive_generatesVector() {
        jobOffer.setStatus(JobStatus.CLOSED);
        when(jobOfferRepository.findById(1000L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenAnswer(i -> i.getArgument(0));
        when(geminiService.getEmbedding(anyString())).thenReturn(new float[]{0.1f, 0.2f});

        JobOffer result = dashboardService.toggleJobStatusAdmin(1000L, JobStatus.ACTIVE);

        assertEquals(JobStatus.ACTIVE, result.getStatus());
        verify(geminiService).getEmbedding(contains("Java Dev"));
        verify(vectorStoreService).saveJobOfferVector(eq(1000L), eq(100L), any(float[].class));
    }

    @Test
    void deleteJobAdmin_success() {
        when(jobOfferRepository.findById(1000L)).thenReturn(Optional.of(jobOffer));

        dashboardService.deleteJobAdmin(1000L);

        verify(vectorStoreService).deleteJobOfferVector(1000L);
        verify(jobOfferRepository).delete(jobOffer);
    }

    @Test
    void getUserProfileAdmin_candidate_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(candidateUser));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));

        Resume resume = new Resume();
        resume.setId(50L);
        resume.setFilePath("/path/to/resume.pdf");
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.of(resume));

        Map<String, Object> result = dashboardService.getUserProfileAdmin(1L);

        assertNotNull(result);
        assertEquals(1L, result.get("id"));
        assertEquals("candidate@test.com", result.get("email"));
        assertEquals("CANDIDATE", result.get("role"));
        assertEquals("John", result.get("firstName"));
        assertEquals("Doe", result.get("lastName"));
        assertEquals(50L, result.get("resumeId"));
        assertEquals("/path/to/resume.pdf", result.get("resumeFilePath"));
    }

    @Test
    void getUserProfileAdmin_recruiter_success() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));

        Map<String, Object> result = dashboardService.getUserProfileAdmin(2L);

        assertNotNull(result);
        assertEquals(2L, result.get("id"));
        assertEquals("recruiter@test.com", result.get("email"));
        assertEquals("RECRUITER", result.get("role"));
        assertEquals("Test Company", result.get("companyName"));
        assertEquals("IT", result.get("companySector"));
        assertEquals("Paris", result.get("companyLocation"));
    }
}
