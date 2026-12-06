package com.recruitment.auth.service;

import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.CompanyRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.auth.dto.LoginRequest;
import com.recruitment.auth.dto.LoginResponse;
import com.recruitment.auth.dto.RegisterRequest;
import com.recruitment.common.DuplicateEmailException;
import com.recruitment.common.InvalidCredentialsException;
import com.recruitment.security.JwtUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private RecruiterRepository recruiterRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_candidate_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("candidate@test.com");
        request.setPassword("password123");
        request.setRole(Role.CANDIDATE);
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setPhone("+123456789");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("candidate@test.com");
        savedUser.setRole(Role.CANDIDATE);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        authService.register(request);

        verify(userRepository).existsByEmail("candidate@test.com");
        verify(userRepository).save(any(User.class));
        verify(candidateRepository).save(any(Candidate.class));
        verify(companyRepository, never()).save(any());
        verify(recruiterRepository, never()).save(any());
    }

    @Test
    void register_recruiter_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("recruiter@test.com");
        request.setPassword("password123");
        request.setRole(Role.RECRUITER);
        request.setCompanyName("Tech Corp");
        request.setCompanySector("IT");
        request.setCompanyLocation("New York");
        request.setCompanyWebsite("https://techcorp.com");
        request.setCompanyDescription("A tech company");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(2L);
        savedUser.setEmail("recruiter@test.com");
        savedUser.setRole(Role.RECRUITER);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        Company savedCompany = new Company();
        savedCompany.setId(1L);
        savedCompany.setName("Tech Corp");
        when(companyRepository.save(any(Company.class))).thenReturn(savedCompany);

        authService.register(request);

        verify(userRepository).save(any(User.class));
        verify(companyRepository).save(any(Company.class));
        verify(recruiterRepository).save(any(Recruiter.class));
        verify(candidateRepository, never()).save(any());
    }

    @Test
    void register_recruiter_companyNameNull_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("recruiter@test.com");
        request.setPassword("password123");
        request.setRole(Role.RECRUITER);
        request.setCompanyName(null);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(3L);
        savedUser.setEmail("recruiter@test.com");
        savedUser.setRole(Role.RECRUITER);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(request);

        ArgumentCaptor<Company> companyCaptor = ArgumentCaptor.forClass(Company.class);
        verify(companyRepository).save(companyCaptor.capture());
        assertEquals("New Company", companyCaptor.getValue().getName());
    }

    @Test
    void register_emailAlreadyExists_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("existing@test.com");
        request.setPassword("password123");
        request.setRole(Role.CANDIDATE);

        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
        verify(candidateRepository, never()).save(any());
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@test.com");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setEmail("user@test.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.ADMINISTRATOR);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtils.generateToken(anyString(), anyString())).thenReturn("test-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("test-token", response.getToken());
        assertEquals("user@test.com", response.getEmail());
        assertEquals(Role.ADMINISTRATOR, response.getRole());
        assertEquals(user.getId(), response.getProfileId());
        assertEquals("Administrator", response.getName());
    }

    @Test
    void login_candidate_returnsProfileIdAndName() {
        LoginRequest request = new LoginRequest();
        request.setEmail("candidate@test.com");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setEmail("candidate@test.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.CANDIDATE);

        Candidate candidate = new Candidate();
        candidate.setId(10L);
        candidate.setUser(user);
        candidate.setFirstName("Jane");
        candidate.setLastName("Smith");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtils.generateToken(anyString(), anyString())).thenReturn("test-token");
        when(candidateRepository.findByUserId(anyLong())).thenReturn(Optional.of(candidate));

        LoginResponse response = authService.login(request);

        assertEquals(10L, response.getProfileId());
        assertEquals("Jane Smith", response.getName());
    }

    @Test
    void login_recruiter_returnsCompanyName() {
        LoginRequest request = new LoginRequest();
        request.setEmail("recruiter@test.com");
        request.setPassword("password123");

        User user = new User();
        user.setId(2L);
        user.setEmail("recruiter@test.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.RECRUITER);

        Company company = new Company();
        company.setId(1L);
        company.setName("Tech Corp");

        Recruiter recruiter = new Recruiter();
        recruiter.setId(20L);
        recruiter.setUser(user);
        recruiter.setCompany(company);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtils.generateToken(anyString(), anyString())).thenReturn("test-token");
        when(recruiterRepository.findByUserId(anyLong())).thenReturn(Optional.of(recruiter));

        LoginResponse response = authService.login(request);

        assertEquals(20L, response.getProfileId());
        assertEquals("Tech Corp", response.getName());
    }

    @Test
    void login_userNotFound_throwsException() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@test.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }

    @Test
    void login_invalidCredentials_throwsException() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@test.com");
        request.setPassword("wrongpassword");

        User user = new User();
        user.setEmail("user@test.com");
        user.setPasswordHash("encodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }
}
