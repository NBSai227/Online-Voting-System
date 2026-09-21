package com.votesecure.repository;

import com.votesecure.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    List<Candidate> findByElectionIdOrderByName(Long electionId);
    List<Candidate> findAllByOrderByName();
    long countByElectionId(Long electionId);
}
