package com.recruitment.account.repository;

import com.recruitment.account.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    Optional<Candidate> findByUserId(Long id);
    Optional<Candidate> findByUserEmail(String email);
}
