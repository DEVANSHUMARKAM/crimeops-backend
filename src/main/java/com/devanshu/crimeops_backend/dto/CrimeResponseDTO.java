package com.devanshu.crimeops_backend.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CrimeResponseDTO {
    private UUID crimeId;
    private String caseNumber;
    private String crimeType;
    private String category;
    private String status;
    private String description;
    private String reportedBy;
    private String assignedOfficer;
    private LocalDateTime occurredAt;
    private LocalDateTime closedAt;
    private String remarks;
    private Double latitude;
    private Double longitude;
    private Integer jurisdictionId;
    private String jurisdictionName;
}