package com.devanshu.crimeops_backend.repository;

import com.devanshu.crimeops_backend.model.Jurisdiction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface JurisdictionRepository extends JpaRepository<Jurisdiction, Integer> {

    // Find which jurisdiction a point belongs to
    @Query(value = """
        SELECT * FROM jurisdictions j
        WHERE ST_Contains(
            j.boundary,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)
        )
        LIMIT 1
        """, nativeQuery = true)
    Optional<Jurisdiction> findByPoint(@Param("lat") Double lat, @Param("lng") Double lng);

    // Get crime stats per jurisdiction
    @Query(value = """
        SELECT
            j.id,
            j.name,
            j.short_name,
            COUNT(c.crime_id)           AS total_crimes,
            COUNT(CASE WHEN c.status = 'OPEN'   THEN 1 END) AS open_crimes,
            COUNT(CASE WHEN c.status = 'CLOSED' THEN 1 END) AS closed_crimes,
            MODE() WITHIN GROUP (ORDER BY c.crime_type) AS primary_crime_type
        FROM jurisdictions j
        LEFT JOIN crimes_nagpur c ON c.jurisdiction_id = j.id
        GROUP BY j.id, j.name, j.short_name
        ORDER BY total_crimes DESC
        """, nativeQuery = true)
    List<Object[]> getJurisdictionStats();

    // Border crimes — within 50m of any jurisdiction boundary
    @Query(value = """
        SELECT c.*, j.name AS jurisdiction_name
        FROM crimes_nagpur c
        CROSS JOIN jurisdictions j
        WHERE ST_DWithin(
            j.boundary::geography,
            c.location::geography,
            50
        )
        AND c.jurisdiction_id != j.id
        """, nativeQuery = true)
    List<Object[]> findBorderCrimes();
}