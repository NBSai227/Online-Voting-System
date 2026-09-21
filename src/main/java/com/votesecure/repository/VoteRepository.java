package com.votesecure.repository;

import com.votesecure.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByUserIdAndElectionId(Long userId, Long electionId);

    Optional<Vote> findByUserIdAndElectionId(Long userId, Long electionId);

    long countByElectionId(Long electionId);
    long countByCandidateId(Long candidateId);

    @Query("SELECT v FROM Vote v JOIN FETCH v.user JOIN FETCH v.candidate JOIN FETCH v.election ORDER BY v.votedAt DESC")
    List<Vote> findRecentVotes();

    @Query("SELECT v.candidate.id, COUNT(v) FROM Vote v WHERE v.election.id = :electionId GROUP BY v.candidate.id")
    List<Object[]> countVotesByCandidate(@Param("electionId") Long electionId);
}
