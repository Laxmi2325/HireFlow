
package com.hireflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entity.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    long countByStatus(String status);

    Optional<Candidate> findByApplicationReferenceAndEmailIgnoreCase(
            String applicationReference,
            String email
    );

}
