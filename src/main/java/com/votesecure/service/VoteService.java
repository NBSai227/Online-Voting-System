package com.votesecure.service;

import com.votesecure.dto.Dtos.*;
import com.votesecure.entity.*;
import com.votesecure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository      voteRepository;
    private final ElectionRepository  electionRepository;
    private final CandidateRepository candidateRepository;
    private final UserRepository      userRepository;

    @Transactional
    public Map<String, Object> castVote(VoteRequest req, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        Election election = electionRepository.findById(req.getElectionId())
                .orElseThrow(() -> new RuntimeException("Election not found."));

        if (election.getStatus() != Election.Status.active) {
            throw new RuntimeException("Election is not currently active.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartTime()) || now.isAfter(election.getEndTime())) {
            throw new RuntimeException("Voting window is closed.");
        }

        Candidate candidate = candidateRepository.findById(req.getCandidateId())
                .orElseThrow(() -> new RuntimeException("Candidate not found."));
        if (!candidate.getElection().getId().equals(req.getElectionId())) {
            throw new RuntimeException("Invalid candidate for this election.");
        }

        if (voteRepository.existsByUserIdAndElectionId(user.getId(), election.getId())) {
            throw new RuntimeException("You have already voted in this election.");
        }

        Vote vote = Vote.builder()
                .user(user).candidate(candidate).election(election)
                .build();
        voteRepository.save(vote);

        Map<String, Object> confirmation = new LinkedHashMap<>();
        confirmation.put("election",  election.getTitle());
        confirmation.put("candidate", candidate.getName());
        confirmation.put("party",     candidate.getParty());
        confirmation.put("voted_at",  LocalDateTime.now().toString());
        return confirmation;
    }

    public VoteStatusDto checkStatus(Long electionId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));
        Optional<Vote> vote = voteRepository.findByUserIdAndElectionId(user.getId(), electionId);
        if (vote.isEmpty()) return VoteStatusDto.builder().hasVoted(false).build();

        Vote v = vote.get();
        VoteInfoDto info = VoteInfoDto.builder()
                .candidateName(v.getCandidate().getName())
                .party(v.getCandidate().getParty())
                .votedAt(v.getVotedAt())
                .build();
        return VoteStatusDto.builder().hasVoted(true).voteInfo(info).build();
    }

    public ResultsResponse getResults(Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found."));

        List<Candidate> candidates = candidateRepository.findByElectionIdOrderByName(electionId);

        // Build vote count map
        List<Object[]> raw = voteRepository.countVotesByCandidate(electionId);
        Map<Long, Long> voteCounts = new HashMap<>();
        for (Object[] row : raw) {
            voteCounts.put((Long) row[0], (Long) row[1]);
        }

        long totalVotes = voteCounts.values().stream().mapToLong(Long::longValue).sum();

        List<ResultDto> results = candidates.stream().map(c -> {
            long count = voteCounts.getOrDefault(c.getId(), 0L);
            String pct = totalVotes > 0
                    ? String.format("%.1f", (count * 100.0 / totalVotes))
                    : "0.0";
            return ResultDto.builder()
                    .id(c.getId()).name(c.getName()).party(c.getParty())
                    .voteCount(count).percentage(pct)
                    .build();
        }).sorted(Comparator.comparingLong(ResultDto::getVoteCount).reversed()).toList();

        ElectionDto eDto = ElectionDto.builder()
                .id(election.getId()).title(election.getTitle())
                .description(election.getDescription())
                .startTime(election.getStartTime()).endTime(election.getEndTime())
                .status(election.getStatus().name())
                .build();

        return ResultsResponse.builder()
                .election(eDto).results(results).totalVotes(totalVotes)
                .build();
    }
}
