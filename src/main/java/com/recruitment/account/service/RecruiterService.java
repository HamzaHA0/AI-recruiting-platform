package com.recruitment.account.service;

import com.recruitment.account.dto.CompanyUpdateRequest;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CompanyRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.common.ResourceNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruiterService {

    private final UserRepository userRepository;
    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;

    public RecruiterService(UserRepository userRepository, RecruiterRepository recruiterRepository,
                            CompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.recruiterRepository = recruiterRepository;
        this.companyRepository = companyRepository;
    }

    public Recruiter getCurrentRecruiter() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
        return recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    public Company getCompany() {
        return getCurrentRecruiter().getCompany();
    }

    @Transactional
    public Company updateCompany(CompanyUpdateRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Company company = recruiter.getCompany();
        company.setName(request.getName());
        company.setDescription(request.getDescription());
        company.setSector(request.getSector());
        company.setLocation(request.getLocation());
        company.setWebsite(request.getWebsite());
        return companyRepository.save(company);
    }
}
