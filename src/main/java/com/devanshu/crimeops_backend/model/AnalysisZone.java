package com.devanshu.crimeops_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "analysis_zones")
@Data
@NoArgsConstructor
public class AnalysisZone {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "zone_id")
    private UUID zoneId;

    @Column(name = "zone_type", nullable = false, length = 20)
    private String zoneType;        // CAMERA | KOBAN | PATROL

    @Column(name = "center_lat", nullable = false)
    private Double centerLat;

    @Column(name = "center_lng", nullable = false)
    private Double centerLng;

    @Column(name = "radius_meters", nullable = false)
    private Double radiusMeters;

    @Column(name = "crime_count")
    private Integer crimeCount;

    @Column(name = "dominant_crime", length = 50)
    private String dominantCrime;

    @Column(name = "center_point", columnDefinition = "geography(Point, 4326)")
    private Point centerPoint;

    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt = LocalDateTime.now();
}