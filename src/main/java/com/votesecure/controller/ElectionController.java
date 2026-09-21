package com.votesecure.controller;

import com.votesecure.dto.Dtos.*;
import com.votesecure.service.ElectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/elections")
@RequiredArgsConstructor
public class ElectionController {

    private final ElectionService electionService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        List<ElectionDto> elections = electionService.getAll();
        return ResponseEntity.ok(Map.of("success", true, "elections", elections));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("success", true, "election", electionService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> create(@Valid @RequestBody ElectionRequest req) {
        ElectionDto created = electionService.create(req);
        return ResponseEntity.status(201).body(ApiResponse.ok("Election created successfully.", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody ElectionRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Election updated successfully.", electionService.update(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        electionService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Election deleted successfully."));
    }
}
