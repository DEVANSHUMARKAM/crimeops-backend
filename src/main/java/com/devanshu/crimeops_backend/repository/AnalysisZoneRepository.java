package com.devanshu.crimeops_backend.repository;

import com.devanshu.crimeops_backend.model.AnalysisZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AnalysisZoneRepository extends JpaRepository<AnalysisZone, UUID> {

    List<AnalysisZone> findByZoneType(String zoneType);

    void deleteAllByZoneType(String zoneType);
}