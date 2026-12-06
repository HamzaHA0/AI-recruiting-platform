package com.recruitment.dashboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.dashboard.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private DashboardService dashboardService;

    private JobOffer jobOffer;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        jobOffer = new JobOffer();
        jobOffer.setId(100L);
        jobOffer.setTitle("Mock Architect Job");
        jobOffer.setStatus(JobStatus.ACTIVE);
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void getAllJobs_success() throws Exception {
        when(dashboardService.getAllJobs()).thenReturn(Collections.singletonList(jobOffer));

        mockMvc.perform(get("/api/admin/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].title").value("Mock Architect Job"));

        verify(dashboardService).getAllJobs();
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void updateJobStatus_success() throws Exception {
        jobOffer.setStatus(JobStatus.CLOSED);
        when(dashboardService.toggleJobStatusAdmin(eq(100L), eq(JobStatus.CLOSED))).thenReturn(jobOffer);

        mockMvc.perform(put("/api/admin/jobs/100/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLOSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        verify(dashboardService).toggleJobStatusAdmin(eq(100L), eq(JobStatus.CLOSED));
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void deleteJob_success() throws Exception {
        doNothing().when(dashboardService).deleteJobAdmin(100L);

        mockMvc.perform(delete("/api/admin/jobs/100")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Job offer ID 100 has been successfully deleted."));

        verify(dashboardService).deleteJobAdmin(100L);
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMINISTRATOR"})
    void getUserProfile_success() throws Exception {
        Map<String, Object> profileMock = Map.of(
                "id", 1L,
                "email", "candidate@test.com",
                "role", "CANDIDATE",
                "firstName", "John",
                "lastName", "Doe"
        );
        when(dashboardService.getUserProfileAdmin(1L)).thenReturn(profileMock);

        mockMvc.perform(get("/api/admin/users/1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("candidate@test.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));

        verify(dashboardService).getUserProfileAdmin(1L);
    }
}
