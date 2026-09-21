package com.votesecure.controller;

import com.votesecure.dto.Dtos.*;
import com.votesecure.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(required = false) Long election_id) {
        return ResponseEntity.ok(Map.of("success", true,
                "candidates", candidateService.getAll(election_id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> add(@Valid @RequestBody CandidateRequest req) {
        CandidateDto c = candidateService.add(req);
        return ResponseEntity.status(201).body(ApiResponse.ok("Candidate added successfully.", c));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                               @RequestBody CandidateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Candidate updated successfully.", candidateService.update(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        candidateService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Candidate deleted successfully."));
    }
}
