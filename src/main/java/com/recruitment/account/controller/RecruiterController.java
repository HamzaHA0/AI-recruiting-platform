package com.recruitment.account.controller;

import com.recruitment.account.dto.CompanyUpdateRequest;
import com.recruitment.account.entity.Company;
import com.recruitment.account.service.RecruiterService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @GetMapping("/company")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<Company> getCompany() {
        return ResponseEntity.ok(recruiterService.getCompany());
    }

    @PutMapping("/company")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<Company> updateCompany(@RequestBody CompanyUpdateRequest request) {
        return ResponseEntity.ok(recruiterService.updateCompany(request));
    }
}
