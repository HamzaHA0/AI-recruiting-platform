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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Error: Email is already registered!");
        }

        // Create User
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user = userRepository.save(user);

        if (request.getRole() == Role.CANDIDATE) {
            Candidate candidate = new Candidate();
            candidate.setUser(user);
            candidate.setFirstName(request.getFirstName());
            candidate.setLastName(request.getLastName());
            candidate.setPhone(request.getPhone());
            candidate.setSkills("[]"); // Initialize empty skills JSON array
            candidateRepository.save(candidate);
        } else if (request.getRole() == Role.RECRUITER) {
            // Find or create company
            Company company = new Company();
            company.setName(request.getCompanyName() != null ? request.getCompanyName() : "New Company");
            company.setSector(request.getCompanySector());
            company.setLocation(request.getCompanyLocation());
            company.setWebsite(request.getCompanyWebsite());
            company.setDescription(request.getCompanyDescription());
            company = companyRepository.save(company);

            Recruiter recruiter = new Recruiter();
            recruiter.setUser(user);
            recruiter.setCompany(company);
            recruiterRepository.save(recruiter);
        }
    }

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPasswordHash())) {
            throw new InvalidCredentialsException("Error: Invalid email or password!");
        }

        User user = userOpt.get();
        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

        Long profileId = null;
        String name = "";

        if (user.getRole() == Role.CANDIDATE) {
            Optional<Candidate> candidate = candidateRepository.findByUserId(user.getId());
            if (candidate.isPresent()) {
                profileId = candidate.get().getId();
                name = candidate.get().getFirstName() + " " + candidate.get().getLastName();
            }
        } else if (user.getRole() == Role.RECRUITER) {
            Optional<Recruiter> recruiter = recruiterRepository.findByUserId(user.getId());
            if (recruiter.isPresent()) {
                profileId = recruiter.get().getId();
                name = recruiter.get().getCompany().getName();
            }
        } else {
            profileId = user.getId();
            name = "Administrator";
        }

        return new LoginResponse(token, user.getEmail(), user.getRole(), profileId, name);
    }
}
