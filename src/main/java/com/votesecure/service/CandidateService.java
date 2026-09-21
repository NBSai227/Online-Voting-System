package com.votesecure.service;

import com.votesecure.dto.Dtos.*;
import com.votesecure.entity.*;
import com.votesecure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final ElectionRepository  electionRepository;

    public List<CandidateDto> getAll(Long electionId) {
        List<Candidate> list = electionId != null
                ? candidateRepository.findByElectionIdOrderByName(electionId)
                : candidateRepository.findAllByOrderByName();
        return list.stream().map(this::toDto).toList();
    }

    @Transactional
    public CandidateDto add(CandidateRequest req) {
        Election election = electionRepository.findById(req.getElectionId())
                .orElseThrow(() -> new RuntimeException("Election not found."));
        Candidate c = Candidate.builder()
                .name(req.getName())
                .party(req.getParty())
                .bio(req.getBio())
                .election(election)
                .build();
        return toDto(candidateRepository.save(c));
    }

    @Transactional
    public CandidateDto update(Long id, CandidateRequest req) {
        Candidate c = findOrThrow(id);
        c.setName(req.getName());
        c.setParty(req.getParty());
        c.setBio(req.getBio());
        return toDto(candidateRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        if (!candidateRepository.existsById(id))
            throw new RuntimeException("Candidate not found.");
        candidateRepository.deleteById(id);
    }

    private Candidate findOrThrow(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found."));
    }

    private CandidateDto toDto(Candidate c) {
        return CandidateDto.builder()
                .id(c.getId())
                .name(c.getName())
                .party(c.getParty())
                .bio(c.getBio())
                .electionId(c.getElection().getId())
                .electionTitle(c.getElection().getTitle())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
