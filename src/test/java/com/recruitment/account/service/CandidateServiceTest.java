package com.recruitment.account.service;

import com.recruitment.account.dto.ProfileUpdateRequest;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    private User user;
    private Candidate candidate;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("candidate@test.com");
        user.setRole(Role.CANDIDATE);

        candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(user);
        candidate.setFirstName("John");
        candidate.setLastName("Doe");
        candidate.setPhone("+123456789");
        candidate.setSkills("[\"Java\"]");
        candidate.setExperienceSummary("5 years");
    }

    private void mockSecurityContext(String email) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(email);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void getCandidateById_success() {
        when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidate));

        Candidate result = candidateService.getCandidateById(10L);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        verify(candidateRepository).findById(10L);
    }

    @Test
    void getCandidateById_notFound_throwsException() {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> candidateService.getCandidateById(99L));
    }

    @Test
    void getProfile_success() {
        mockSecurityContext("candidate@test.com");
        when(userRepository.findByEmail("candidate@test.com")).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));

        Candidate result = candidateService.getProfile();

        assertNotNull(result);
        assertEquals(10L, result.getId());
        verify(userRepository).findByEmail("candidate@test.com");
        verify(candidateRepository).findByUserId(1L);
    }

    @Test
    void updateProfile_success() {
        mockSecurityContext("candidate@test.com");
        when(userRepository.findByEmail("candidate@test.com")).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setPhone("+987654321");
        request.setExperienceSummary("10 years");
        request.setSkills("[\"Java\", \"Spring\"]");

        Candidate result = candidateService.updateProfile(request);

        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("+987654321", result.getPhone());
        assertEquals("10 years", result.getExperienceSummary());
        assertEquals("[\"Java\", \"Spring\"]", result.getSkills());
        verify(candidateRepository).save(candidate);
    }

    @Test
    void updateSkills_success() {
        mockSecurityContext("candidate@test.com");
        when(userRepository.findByEmail("candidate@test.com")).thenReturn(Optional.of(user));
        when(candidateRepository.findByUserId(1L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Candidate result = candidateService.updateSkills("[\"Kotlin\", \"Android\"]");

        assertNotNull(result);
        assertEquals("[\"Kotlin\", \"Android\"]", result.getSkills());
        verify(candidateRepository).save(candidate);
    }
}
