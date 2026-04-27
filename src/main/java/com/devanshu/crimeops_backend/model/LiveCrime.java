package com.devanshu.crimeops_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "live_crimes")
@Data
@NoArgsConstructor
public class LiveCrime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "crime_type", nullable = false, length = 50)
    private String crimeType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "occurred_at")
    private LocalDateTime occurredAt = LocalDateTime.now();

    @Column(name = "occurred_date")
    private LocalDate occurredDate = LocalDate.now();

    @Column(name = "is_notified")
    private Boolean isNotified = false;

    @Column(name = "jurisdiction_name", length = 100)
    private String jurisdictionName;

    @Column(name = "location", columnDefinition = "geography(Point, 4326)")
    private Point location;
}