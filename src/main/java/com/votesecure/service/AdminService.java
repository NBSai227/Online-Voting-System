package com.votesecure.service;

import com.votesecure.dto.Dtos.*;
import com.votesecure.entity.User;
import com.votesecure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository      userRepository;
    private final ElectionRepository  electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository      voteRepository;

    public Map<String, Object> getDashboard() {
        DashboardStats stats = DashboardStats.builder()
                .totalVoters(userRepository.findByRoleOrderByCreatedAtDesc(User.Role.voter).size())
                .totalElections(electionRepository.count())
                .activeElections(electionRepository.countActive())
                .totalVotes(voteRepository.count())
                .totalCandidates(candidateRepository.count())
                .build();

        List<RecentVoteDto> recentVotes = voteRepository.findRecentVotes()
                .stream().limit(10).map(v -> RecentVoteDto.builder()
                        .voterName(v.getUser().getName())
                        .electionTitle(v.getElection().getTitle())
                        .candidateName(v.getCandidate().getName())
                        .votedAt(v.getVotedAt())
                        .build()).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("stats", stats);
        result.put("recent_votes", recentVotes);
        return result;
    }

    public List<Map<String, Object>> getVotersDetailed() {
        List<Vote> allVotes = voteRepository.findRecentVotes();
        return userRepository.findAllOrderByCreatedAtDesc().stream().map(u -> {
            long votesCast = allVotes.stream()
                    .filter(v -> v.getUser().getId().equals(u.getId())).count();
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",         u.getId());
            map.put("name",       u.getName());
            map.put("email",      u.getEmail());
            map.put("role",       u.getRole().name());
            map.put("votes_cast", votesCast);
            map.put("created_at", u.getCreatedAt() != null ? u.getCreatedAt().toString() : "");
            return map;
        }).toList();
    }

    @Transactional
    public void deleteVoter(Long id, Long requesterId) {
        if (id.equals(requesterId)) throw new RuntimeException("Cannot delete your own account.");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Voter not found."));
        if (user.getRole() == User.Role.admin)
            throw new RuntimeException("Cannot delete admin accounts.");
        userRepository.deleteById(id);
    }
}
