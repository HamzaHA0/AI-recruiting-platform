package com.recruitment.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CompanyRepository;
import com.recruitment.account.repository.RecruiterRepository;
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
class RecruiterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private RecruiterRepository recruiterRepository;

    @MockitoBean
    private CompanyRepository companyRepository;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("recruiter@test.com");
        user.setRole(Role.RECRUITER);
        return user;
    }

    private Company createCompany() {
        Company company = new Company();
        company.setId(5L);
        company.setName("Tech Corp");
        company.setSector("IT");
        company.setLocation("New York");
        company.setWebsite("https://techcorp.com");
        company.setDescription("A tech company");
        return company;
    }

    private Recruiter createRecruiter() {
        Recruiter recruiter = new Recruiter();
        recruiter.setId(20L);
        recruiter.setUser(createUser());
        recruiter.setCompany(createCompany());
        return recruiter;
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void getCompany_success() throws Exception {
        User user = createUser();
        Recruiter recruiter = createRecruiter();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(recruiterRepository.findByUserId(anyLong())).thenReturn(Optional.of(recruiter));

        mockMvc.perform(get("/api/recruiters/company"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Tech Corp"))
                .andExpect(jsonPath("$.sector").value("IT"))
                .andExpect(jsonPath("$.location").value("New York"))
                .andExpect(jsonPath("$.website").value("https://techcorp.com"))
                .andExpect(jsonPath("$.description").value("A tech company"));
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void updateCompany_success() throws Exception {
        User user = createUser();
        Recruiter recruiter = createRecruiter();
        Company company = recruiter.getCompany();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(recruiterRepository.findByUserId(anyLong())).thenReturn(Optional.of(recruiter));
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Company updateData = new Company();
        updateData.setName("New Corp");
        updateData.setSector("Finance");
        updateData.setLocation("London");
        updateData.setWebsite("https://newcorp.com");
        updateData.setDescription("A new company");

        mockMvc.perform(put("/api/recruiters/company")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Corp"))
                .andExpect(jsonPath("$.sector").value("Finance"))
                .andExpect(jsonPath("$.location").value("London"))
                .andExpect(jsonPath("$.website").value("https://newcorp.com"))
                .andExpect(jsonPath("$.description").value("A new company"));
    }

    @Test
    @WithMockUser(username = "recruiter@test.com", roles = {"RECRUITER"})
    void getCompany_userNotFound_returnsNotFound() throws Exception {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/recruiters/company"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Authenticated user not found"));
    }

    @Test
    void getCompany_unauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/recruiters/company"))
                .andExpect(status().isUnauthorized());
    }

}
