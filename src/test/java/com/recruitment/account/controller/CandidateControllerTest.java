package com.recruitment.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.UserRepository;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("candidate@test.com");
        user.setRole(Role.CANDIDATE);
        return user;
    }

    private Candidate createCandidate() {
        Candidate candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(createUser());
        candidate.setFirstName("John");
        candidate.setLastName("Doe");
        candidate.setPhone("+123456789");
        candidate.setSkills("[\"Java\", \"Spring\"]");
        candidate.setExperienceSummary("5 years experience");
        return candidate;
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void getProfile_success() throws Exception {
        User user = createUser();
        Candidate candidate = createCandidate();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(anyLong())).thenReturn(Optional.of(candidate));

        mockMvc.perform(get("/api/candidates/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.phone").value("+123456789"))
                .andExpect(jsonPath("$.skills").value("[\"Java\", \"Spring\"]"));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void getProfile_userNotFound_returnsNotFound() throws Exception {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/candidates/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Authenticated user not found"));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void updateProfile_success() throws Exception {
        User user = createUser();
        Candidate candidate = createCandidate();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(anyLong())).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Map<String, String> updateRequest = Map.of(
                "firstName", "Jane",
                "lastName", "Smith",
                "phone", "+987654321",
                "experienceSummary", "10 years experience",
                "skills", "[\"Java\", \"Spring Boot\", \"MySQL\"]"
        );

        mockMvc.perform(put("/api/candidates/profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.phone").value("+987654321"))
                .andExpect(jsonPath("$.experienceSummary").value("10 years experience"))
                .andExpect(jsonPath("$.skills").value("[\"Java\", \"Spring Boot\", \"MySQL\"]"));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void updateSkills_success() throws Exception {
        User user = createUser();
        Candidate candidate = createCandidate();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(anyLong())).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Map<String, String> skillsRequest = Map.of("skills", "[\"Python\", \"Django\"]");

        mockMvc.perform(put("/api/candidates/skills")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(skillsRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills").value("[\"Python\", \"Django\"]"));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void updateSkills_nullSkills_throwsBadRequest() throws Exception {
        mockMvc.perform(put("/api/candidates/skills")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("'skills' field cannot be null"));
    }

    @Test
    @WithMockUser(username = "other@test.com", roles = {"CANDIDATE"})
    void getProfile_candidateProfileNotFound_returnsNotFound() throws Exception {
        User user = createUser();
        user.setEmail("other@test.com");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/candidates/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Candidate profile not found"));
    }

    @Test
    void getProfile_unauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/candidates/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void getCandidateProfileById_recruiterSuccess() throws Exception {
        Candidate candidate = createCandidate();
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));

        mockMvc.perform(get("/api/candidates/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    @WithMockUser(username = "candidate@test.com", roles = {"CANDIDATE"})
    void getCandidateProfileById_candidateForbidden() throws Exception {
        mockMvc.perform(get("/api/candidates/10"))
                .andExpect(status().isForbidden());
    }

}
