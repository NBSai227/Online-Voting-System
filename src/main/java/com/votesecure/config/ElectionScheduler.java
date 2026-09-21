package com.votesecure.config;

import com.votesecure.entity.Election;
import com.votesecure.repository.ElectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ElectionScheduler {

    private final ElectionRepository electionRepository;

    @Scheduled(fixedRate = 60_000) // every 60 seconds
    @Transactional
    public void updateElectionStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<Election> all = electionRepository.findAll();
        for (Election e : all) {
            Election.Status computed;
            if (now.isBefore(e.getStartTime()))       computed = Election.Status.upcoming;
            else if (now.isAfter(e.getEndTime()))     computed = Election.Status.ended;
            else                                       computed = Election.Status.active;

            if (!e.getStatus().equals(computed)) {
                e.setStatus(computed);
                electionRepository.save(e);
            }
        }
    }
}
