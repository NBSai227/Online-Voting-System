package com.votesecure.service;

import com.votesecure.dto.Dtos.*;
import com.votesecure.entity.Election;
import com.votesecure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public List<ElectionDto> getAll() {
        return electionRepository.findAllOrderByCreatedAtDesc()
                .stream().map(this::toDto).toList();
    }

    public ElectionDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Transactional
    public ElectionDto create(ElectionRequest req) {
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new RuntimeException("End time must be after start time.");
        }
        LocalDateTime now = LocalDateTime.now();
        Election.Status status;
        if (now.isBefore(req.getStartTime()))      status = Election.Status.upcoming;
        else if (now.isAfter(req.getEndTime()))    status = Election.Status.ended;
        else                                        status = Election.Status.active;

        Election e = Election.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .status(status)
                .build();
        return toDto(electionRepository.save(e));
    }

    @Transactional
    public ElectionDto update(Long id, ElectionRequest req) {
        Election e = findOrThrow(id);
        e.setTitle(req.getTitle());
        e.setDescription(req.getDescription());
        e.setStartTime(req.getStartTime());
        e.setEndTime(req.getEndTime());
        return toDto(electionRepository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        if (!electionRepository.existsById(id))
            throw new RuntimeException("Election not found.");
        electionRepository.deleteById(id);
    }

    private Election findOrThrow(Long id) {
        return electionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Election not found."));
    }

    public ElectionDto toDto(Election e) {
        long candidates = candidateRepository.countByElectionId(e.getId());
        long votes      = voteRepository.countByElectionId(e.getId());
        return ElectionDto.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .startTime(e.getStartTime())
                .endTime(e.getEndTime())
                .status(e.getStatus().name())
                .createdAt(e.getCreatedAt())
                .candidateCount(candidates)
                .voteCount(votes)
                .build();
    }
}
