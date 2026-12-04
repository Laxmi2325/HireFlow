
package com.hireflow.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.hireflow.entity.Candidate;
import com.hireflow.entity.Evaluation;
import com.hireflow.repository.CandidateRepository;
import com.hireflow.repository.EvaluationRepository;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin("*")
public class EvaluationController {

    private final EvaluationRepository evaluationRepository;
    private final CandidateRepository candidateRepository;

    public EvaluationController(
            EvaluationRepository evaluationRepository,
            CandidateRepository candidateRepository) {

        this.evaluationRepository = evaluationRepository;
        this.candidateRepository = candidateRepository;
    }

    // View all evaluations
    @GetMapping
    public List<Evaluation> getAllEvaluations() {
        return evaluationRepository.findAll();
    }

    // View evaluations of one candidate
    @GetMapping("/candidate/{candidateId}")
    public List<Evaluation> getByCandidate(
            @PathVariable Long candidateId) {

        return evaluationRepository.findByCandidateId(candidateId);
    }

    // Add candidate to an evaluation round
    @PostMapping("/candidate/{candidateId}")
    public Evaluation addEvaluation(
            @PathVariable Long candidateId,
            @RequestBody Evaluation evaluation) {

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidate not found"));

        if (evaluation.getRoundNumber() < 1 ||
                evaluation.getRoundNumber() > 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Round must be between 1 and 8");
        }

        // Prevent adding the same candidate twice to the same round
        List<Evaluation> existingEvaluations =
                evaluationRepository.findByCandidateId(candidateId);

        boolean alreadyAdded = existingEvaluations.stream()
                .anyMatch(e -> e.getRoundNumber() == evaluation.getRoundNumber());

        if (alreadyAdded) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidate is already added to this round");
        }

        // Score is empty until HR evaluates the candidate
        if (evaluation.getScore() != null &&
                (evaluation.getScore() < 0 ||
                 evaluation.getScore() > evaluation.getMaxScore())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid score");
        }

        evaluation.setCandidate(candidate);
        evaluation.setResult("PENDING");
        evaluation.setScore(null);
        evaluation.setEvaluatedAt(null);

        return evaluationRepository.save(evaluation);
    }

    // Update an existing evaluation
    @PutMapping("/{id}")
    public Evaluation updateEvaluation(
            @PathVariable Long id,
            @RequestBody Evaluation updatedEvaluation) {

        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Evaluation not found"));

        if (updatedEvaluation.getScore() == null ||
                updatedEvaluation.getScore() < 0 ||
                updatedEvaluation.getScore() > evaluation.getMaxScore()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please enter a valid score");
        }

        String result = updatedEvaluation.getResult();

        if (!"PENDING".equals(result) &&
                !"SELECTED".equals(result) &&
                !"REJECTED".equals(result)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid evaluation result");
        }

        evaluation.setScore(updatedEvaluation.getScore());
        evaluation.setResult(result);
        evaluation.setRemarks(updatedEvaluation.getRemarks());
        evaluation.setEvaluatedAt(LocalDateTime.now());

        // Update candidate's overall application status
        Candidate candidate = evaluation.getCandidate();

        if ("REJECTED".equals(result)) {
            candidate.setStatus("REJECTED");

        } else if ("SELECTED".equals(result)
                && evaluation.getRoundNumber() == 8) {
            candidate.setStatus("SELECTED");

        } else {
            candidate.setStatus("IN_PROGRESS");
        }

        candidateRepository.save(candidate);

        return evaluationRepository.save(evaluation);
    }
}
