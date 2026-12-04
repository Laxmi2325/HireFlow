
package com.hireflow.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.hireflow.entity.Candidate;
import com.hireflow.repository.CandidateRepository;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateRepository candidateRepository;

    public CandidateController(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    // Get all candidates
    @GetMapping
    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    // Generate unique application reference
    private String generateReference() {
        return "HF-"
                + java.time.Year.now().getValue()
                + "-"
                + UUID.randomUUID().toString()
                        .substring(0, 6)
                        .toUpperCase();
    }

    // Add candidate without resume (existing endpoint)
    @PostMapping
    public Candidate addCandidate(@RequestBody Candidate candidate) {

        candidate.setApplicationReference(generateReference());

        return candidateRepository.save(candidate);
    }

    // Submit candidate application with PDF resume
    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Candidate applyWithResume(
            @RequestPart("candidate") Candidate candidate,
            @RequestPart("resume") MultipartFile resume) {

        try {

            if (resume == null || resume.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please upload your resume"
                );
            }

            if (resume.getSize() > 5 * 1024 * 1024) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Resume must be smaller than 5 MB"
                );
            }

            String originalFileName = resume.getOriginalFilename();

            if (originalFileName == null
                    || !originalFileName.toLowerCase().endsWith(".pdf")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only PDF resumes are allowed"
                );
            }

            byte[] fileHeader;

            try (var inputStream = resume.getInputStream()) {
                fileHeader = inputStream.readNBytes(5);
            }

            if (!new String(fileHeader).equals("%PDF-")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please upload a valid PDF file"
                );
            }

            Path uploadDirectory = Path.of("uploads", "resumes");

            Files.createDirectories(uploadDirectory);

            String savedFileName = UUID.randomUUID() + ".pdf";

            Path destination = uploadDirectory.resolve(savedFileName);

            Files.copy(
                    resume.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            candidate.setApplicationReference(generateReference());
            candidate.setResumeFileName(originalFileName);
            candidate.setResumeFilePath(
                    destination.toString().replace("\\", "/")
            );

            return candidateRepository.save(candidate);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save resume"
            );
        }
    }

    // Track application using reference number and email
    @GetMapping("/track")
    public Map<String, Object> trackApplication(
            @RequestParam String reference,
            @RequestParam String email) {

        Candidate candidate = candidateRepository
                .findByApplicationReferenceAndEmailIgnoreCase(reference, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        Map<String, Object> result = new HashMap<>();

        result.put("name", candidate.getName());
        result.put("applicationReference",
                candidate.getApplicationReference());
        result.put("jobTitle", candidate.getJob() != null
                ? candidate.getJob().getTitle() : "Not available");
        result.put("appliedAt", candidate.getAppliedAt());
        result.put("status", candidate.getStatus());

        return result;
    }

    // Update candidate
    @PutMapping("/{id}")
    public Candidate updateCandidate(
            @PathVariable Long id,
            @RequestBody Candidate candidate) {

        Candidate existingCandidate = candidateRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Candidate not found"));

        existingCandidate.setName(candidate.getName());
        existingCandidate.setEmail(candidate.getEmail());
        existingCandidate.setPhone(candidate.getPhone());
        existingCandidate.setQualification(candidate.getQualification());
        existingCandidate.setSkills(candidate.getSkills());
        existingCandidate.setStatus(candidate.getStatus());
        existingCandidate.setJob(candidate.getJob());

        return candidateRepository.save(existingCandidate);
    }

    // Delete candidate
    @DeleteMapping("/{id}")
    public String deleteCandidate(@PathVariable Long id) {

        candidateRepository.deleteById(id);

        return "Candidate deleted successfully";
    }
}
