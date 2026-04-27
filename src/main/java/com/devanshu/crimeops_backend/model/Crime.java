package com.devanshu.crimeops_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "crimes_nagpur")
@Data
@NoArgsConstructor
public class Crime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "crime_id")
    private UUID crimeId;

    @Column(name = "case_number", unique = true, length = 50)
    private String caseNumber;

    @Column(name = "crime_type", nullable = false, length = 50)
    private String crimeType;

    @Column(name = "category", length = 20)
    private String category;

    @Column(name = "status", length = 20)
    private String status = "OPEN";

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "reported_by", length = 150)
    private String reportedBy;

    @Column(name = "assigned_officer", length = 150)
    private String assignedOfficer;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "location", columnDefinition = "geography(Point, 4326)")
    private Point location;

    @Column(name = "jurisdiction_id")
    private Integer jurisdictionId;

    @Column(name = "jurisdiction_name", length = 100)
    private String jurisdictionName;
}