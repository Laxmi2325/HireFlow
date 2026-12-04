
package com.hireflow.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.repository.CandidateRepository;

@RestController
@RequestMapping("/api/dashboard")
public class AnalyticsController {

    private final CandidateRepository candidateRepository;

    public AnalyticsController(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @GetMapping("/analytics")
    public Map<String, Long> getAnalytics() {

        long selected = candidateRepository.countByStatus("SELECTED");
        long rejected = candidateRepository.countByStatus("REJECTED");
        long total = candidateRepository.count();

        long pending = total - selected - rejected;

        Map<String, Long> result = new HashMap<>();

        result.put("selected", selected);
        result.put("pending", pending);
        result.put("rejected", rejected);

        return result;
    }
}
