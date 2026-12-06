package com.recruitment.job.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.job.dto.CreateJobRequest;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private RecruiterRepository recruiterRepository;

    @MockitoBean
    private JobService jobService;

    private User recruiterUser;
    private Recruiter recruiter;
    private CreateJobRequest createRequest;
    private JobOffer jobOffer;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        recruiterUser = new User();
        recruiterUser.setId(10L);
        recruiterUser.setEmail("recruiter@test.com");
        recruiterUser.setRole(Role.RECRUITER);

        Company company = new Company();
        company.setId(100L);
        company.setName("Tech Corp");

        recruiter = new Recruiter();
        recruiter.setId(1L);
        recruiter.setUser(recruiterUser);
        recruiter.setCompany(company);

        createRequest = new CreateJobRequest();
        createRequest.setTitle("Java Developer");
        createRequest.setDescription("Spring Boot backend dev");
        createRequest.setRequiredSkills("Java, Spring");
        createRequest.setLocation("Paris");
        createRequest.setContractType("CDI");

        jobOffer = new JobOffer();
        jobOffer.setId(500L);
        jobOffer.setTitle("Java Developer");
        jobOffer.setCompany(company);
        jobOffer.setStatus(JobStatus.ACTIVE);
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void updateJob_success() throws Exception {
        when(userRepository.findByEmail("recruiter@test.com")).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(10L)).thenReturn(Optional.of(recruiter));
        when(jobService.updateJobOffer(eq(500L), any(Recruiter.class), any(CreateJobRequest.class))).thenReturn(jobOffer);

        mockMvc.perform(put("/api/recruiters/jobs/500")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(500))
                .andExpect(jsonPath("$.title").value("Java Developer"));

        verify(jobService).updateJobOffer(eq(500L), any(Recruiter.class), any(CreateJobRequest.class));
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void updateJobStatus_success() throws Exception {
        when(userRepository.findByEmail("recruiter@test.com")).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(10L)).thenReturn(Optional.of(recruiter));
        
        jobOffer.setStatus(JobStatus.CLOSED);
        when(jobService.toggleJobStatus(eq(500L), any(Recruiter.class), eq(JobStatus.CLOSED))).thenReturn(jobOffer);

        mockMvc.perform(put("/api/recruiters/jobs/500/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLOSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        verify(jobService).toggleJobStatus(eq(500L), any(Recruiter.class), eq(JobStatus.CLOSED));
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void deleteJob_success() throws Exception {
        when(userRepository.findByEmail("recruiter@test.com")).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(10L)).thenReturn(Optional.of(recruiter));
        doNothing().when(jobService).deleteJobOffer(eq(500L), any(Recruiter.class));

        mockMvc.perform(delete("/api/recruiters/jobs/500")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Job offer successfully deleted"));

        verify(jobService).deleteJobOffer(eq(500L), any(Recruiter.class));
    }
}
