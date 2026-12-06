package com.recruitment.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.dto.VectorMatch;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.repository.JobOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private GeminiAiService geminiAiService;

    @MockitoBean
    private VectorStoreService vectorStoreService;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private JobOfferRepository jobOfferRepository;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void embedText_success() throws Exception {
        float[] mockEmbedding = {0.1f, 0.2f, 0.3f};
        when(geminiAiService.getEmbedding(anyString())).thenReturn(mockEmbedding);

        Map<String, String> request = Map.of("text", "Software Engineer");

        mockMvc.perform(post("/api/ai/embed")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.embedding").isArray())
                .andExpect(jsonPath("$.dimensions").value(3));
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void matchJobToResumes_success() throws Exception {
        VectorMatch match = new VectorMatch(10L, 0.85f);
        when(vectorStoreService.matchJobToResumes(anyLong(), anyFloat())).thenReturn(List.of(match));

        User user = new User();
        user.setEmail("candidate@test.com");
        
        Candidate candidate = new Candidate();
        candidate.setId(10L);
        candidate.setFirstName("John");
        candidate.setLastName("Doe");
        candidate.setUser(user);
        candidate.setPhone("+12345678");
        candidate.setSkills("[\"Java\"]");
        candidate.setExperienceSummary("Summary");

        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));

        mockMvc.perform(get("/api/ai/match/job-to-resumes")
                        .param("jobId", "1")
                        .param("threshold", "0.60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].matchScore").value(0.85));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void matchResumeToJobs_success() throws Exception {
        VectorMatch match = new VectorMatch(20L, 0.92f);
        when(vectorStoreService.matchResumeToJobs(anyLong(), anyFloat())).thenReturn(List.of(match));

        Company company = new Company();
        company.setName("Test Company");

        JobOffer job = new JobOffer();
        job.setId(20L);
        job.setTitle("Spring Developer");
        job.setDescription("Job Description");
        job.setRequiredSkills("[\"Spring\"]");
        job.setLocation("Remote");
        job.setContractType("CDI");
        job.setCompany(company);

        when(jobOfferRepository.findById(20L)).thenReturn(Optional.of(job));

        mockMvc.perform(get("/api/ai/match/resume-to-jobs")
                        .param("candidateId", "10")
                        .param("threshold", "0.60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[0].title").value("Spring Developer"))
                .andExpect(jsonPath("$[0].matchScore").value(0.92));
    }
}
