package com.devanshu.crimeops_backend.repository;

import com.devanshu.crimeops_backend.model.Crime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CrimeRepository extends JpaRepository<Crime, UUID> {

    List<Crime> findByCategory(String category);

    List<Crime> findBycrimeType(String crimeType);

    @Query(value = """
        SELECT * FROM crimes_nagpur
        WHERE occurred_at >= NOW() - INTERVAL '30 days'
        ORDER BY occurred_at DESC
        """, nativeQuery = true)
    List<Crime> findAllLastThirtyDays();

    @Query(value = """
        SELECT * FROM crimes_nagpur
        WHERE category = :category
        AND occurred_at >= NOW() - INTERVAL '30 days'
        """, nativeQuery = true)
    List<Crime> findByCategoryLast30Days(@Param("category") String category);

    // PostGIS DBSCAN clustering query
    // Groups crimes within 500 meters of each other (min 2 crimes per cluster)
    @Query(value = """
        SELECT
            ST_Y(ST_Centroid(ST_Collect(location::geometry))::geometry) AS center_lat,
            ST_X(ST_Centroid(ST_Collect(location::geometry))::geometry) AS center_lng,
            ST_MaxDistance(
                ST_Centroid(ST_Collect(location::geometry)),
                ST_Collect(location::geometry)
            ) * 111320 AS radius_meters,
            COUNT(*) AS crime_count,
            category,
            MODE() WITHIN GROUP (ORDER BY crime_type) AS dominant_crime
        FROM (
            SELECT *,
                ST_ClusterDBSCAN(location::geometry, eps := 0.005, minpoints := 2)
                    OVER (PARTITION BY category) AS cluster_id
            FROM crimes_nagpur
            WHERE occurred_at >= NOW() - INTERVAL '30 days'
        ) clustered
        WHERE cluster_id IS NOT NULL
        GROUP BY category, cluster_id
        HAVING COUNT(*) >= 2
        """, nativeQuery = true)
    List<Object[]> findCrimeClusters();
}