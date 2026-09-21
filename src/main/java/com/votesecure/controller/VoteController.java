package com.votesecure.controller;

import com.votesecure.dto.Dtos.*;
import com.votesecure.service.VoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> castVote(
            @Valid @RequestBody VoteRequest req,
            @AuthenticationPrincipal UserDetails ud) {
        Map<String, Object> confirmation = voteService.castVote(req, ud.getUsername());
        return ResponseEntity.status(201).body(Map.of(
                "success", true,
                "message", "Vote cast successfully!",
                "confirmation", confirmation));
    }

    @GetMapping("/results")
    public ResponseEntity<Map<String, Object>> getResults(
            @RequestParam Long election_id) {
        ResultsResponse res = voteService.getResults(election_id);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "election", res.getElection(),
                "results", res.getResults(),
                "total_votes", res.getTotalVotes()));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus(
            @RequestParam Long election_id,
            @AuthenticationPrincipal UserDetails ud) {
        VoteStatusDto status = voteService.checkStatus(election_id, ud.getUsername());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "has_voted", status.isHasVoted(),
                "vote_info", status.getVoteInfo() != null ? status.getVoteInfo() : Map.of()));
    }
}
