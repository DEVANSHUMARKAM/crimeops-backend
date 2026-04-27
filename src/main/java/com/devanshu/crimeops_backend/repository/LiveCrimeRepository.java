package com.devanshu.crimeops_backend.repository;

import com.devanshu.crimeops_backend.model.LiveCrime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LiveCrimeRepository extends JpaRepository<LiveCrime, UUID> {

    List<LiveCrime> findByIsNotifiedFalse();

    // Today's crimes only
    List<LiveCrime> findByOccurredDate(LocalDate date);

    // Delete previous day's crimes
    @Modifying
    @Transactional
    @Query("DELETE FROM LiveCrime l WHERE l.occurredDate < :today")
    void deletePreviousDayCrimes(LocalDate today);

    // Count today's crimes
    long countByOccurredDate(LocalDate date);
}