
package com.hireflow.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.hireflow.repository.JobRepository;
import com.hireflow.repository.CandidateRepository;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin("*")
public class DashboardController {

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;

    public DashboardController(
            JobRepository jobRepository,
            CandidateRepository candidateRepository) {

        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
    }

    @GetMapping("/stats")
    public Map<String, Long> getDashboardStats() {

        Map<String, Long> stats = new HashMap<>();

        stats.put("totalCandidates", candidateRepository.count());

        stats.put("totalJobs", jobRepository.count());

        stats.put("shortlisted",
                candidateRepository.countByStatus("SHORTLISTED"));

        stats.put("selected",
                candidateRepository.countByStatus("SELECTED"));

        return stats;
    }
}
