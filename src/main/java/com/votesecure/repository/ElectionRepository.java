package com.votesecure.repository;

import com.votesecure.entity.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ElectionRepository extends JpaRepository<Election, Long> {

    List<Election> findByStatusOrderByCreatedAtDesc(Election.Status status);

    @Query("SELECT e FROM Election e ORDER BY e.createdAt DESC")
    List<Election> findAllOrderByCreatedAtDesc();

    @Query("SELECT COUNT(e) FROM Election e WHERE e.status = 'active'")
    long countActive();
}
