package com.recruitment.account.repository;

import com.recruitment.account.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {
    Optional<Recruiter> findByUserId(Long id);
    Optional<Recruiter> findByUserEmail(String email);
}
