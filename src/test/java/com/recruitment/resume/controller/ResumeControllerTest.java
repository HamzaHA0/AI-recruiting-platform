package com.recruitment.resume.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.application.entity.Application;
import com.recruitment.application.repository.ApplicationRepository;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import com.recruitment.resume.service.ResumeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class ResumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private RecruiterRepository recruiterRepository;

    @MockitoBean
    private ApplicationRepository applicationRepository;

    @MockitoBean
    private ResumeRepository resumeRepository;

    @MockitoBean
    private ResumeService resumeService;

    private User candidateUser;
    private User recruiterUser;
    private User adminUser;
    private Candidate candidate;
    private Recruiter recruiter;
    private Resume resume;
    private Company company;
    private File tempFile;

    @BeforeEach
    void setUp() throws Exception {
        candidateUser = new User();
        candidateUser.setId(1L);
        candidateUser.setEmail("candidate@test.com");
        candidateUser.setRole(Role.CANDIDATE);

        recruiterUser = new User();
        recruiterUser.setId(2L);
        recruiterUser.setEmail("recruiter@test.com");
        recruiterUser.setRole(Role.RECRUITER);

        adminUser = new User();
        adminUser.setId(3L);
        adminUser.setEmail("admin@test.com");
        adminUser.setRole(Role.ADMINISTRATOR);

        candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(candidateUser);
        candidate.setFirstName("John");
        candidate.setLastName("Doe");

        company = new Company();
        company.setId(100L);

        recruiter = new Recruiter();
        recruiter.setId(20L);
        recruiter.setUser(recruiterUser);
        recruiter.setCompany(company);

        // Create a temporary file on disk for file reading tests
        tempFile = File.createTempFile("resume_mock", ".pdf");
        Files.writeString(tempFile.toPath(), "mock resume pdf content");

        resume = new Resume();
        resume.setId(50L);
        resume.setCandidate(candidate);
        resume.setFilePath(tempFile.getAbsolutePath());
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void downloadResume_asAdmin_success() throws Exception {
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.of(resume));

        mockMvc.perform(get("/api/candidates/10/download"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void downloadResume_asCandidate_ownCv_success() throws Exception {
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(userRepository.findByEmail("candidate@test.com")).thenReturn(Optional.of(candidateUser));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.of(resume));

        mockMvc.perform(get("/api/candidates/10/download"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "other_candidate@test.com", roles = {"CANDIDATE"})
    void downloadResume_asCandidate_otherCv_forbidden() throws Exception {
        User otherCandidateUser = new User();
        otherCandidateUser.setId(99L);
        otherCandidateUser.setEmail("other_candidate@test.com");
        otherCandidateUser.setRole(Role.CANDIDATE);

        Candidate otherCandidate = new Candidate();
        otherCandidate.setId(990L);
        otherCandidate.setUser(otherCandidateUser);

        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(userRepository.findByEmail("other_candidate@test.com")).thenReturn(Optional.of(otherCandidateUser));
        when(candidateRepository.findByUserId(99L)).thenReturn(Optional.of(otherCandidate));

        mockMvc.perform(get("/api/candidates/10/download"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void downloadResume_asRecruiter_withApplication_success() throws Exception {
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(userRepository.findByEmail("recruiter@test.com")).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));

        JobOffer job = new JobOffer();
        job.setId(1000L);
        job.setCompany(company);

        Application app = new Application();
        app.setId(5000L);
        app.setJob(job);

        when(applicationRepository.findByCandidateId(10L)).thenReturn(Collections.singletonList(app));
        when(resumeRepository.findByCandidateId(10L)).thenReturn(Optional.of(resume));

        mockMvc.perform(get("/api/candidates/10/download"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void downloadResume_asRecruiter_withoutApplication_forbidden() throws Exception {
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));
        when(userRepository.findByEmail("recruiter@test.com")).thenReturn(Optional.of(recruiterUser));
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));

        Company otherCompany = new Company();
        otherCompany.setId(999L);

        JobOffer job = new JobOffer();
        job.setId(1000L);
        job.setCompany(otherCompany);

        Application app = new Application();
        app.setId(5000L);
        app.setJob(job);

        when(applicationRepository.findByCandidateId(10L)).thenReturn(Collections.singletonList(app));

        mockMvc.perform(get("/api/candidates/10/download"))
                .andExpect(status().isForbidden());
    }
}
