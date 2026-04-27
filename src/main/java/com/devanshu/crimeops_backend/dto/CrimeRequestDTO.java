package com.devanshu.crimeops_backend.dto;

import lombok.Data;

@Data
public class CrimeRequestDTO {
    private String crimeType;
    private String description;
    private String reportedBy;

    private String occurredAt;

    private Double latitude;
    private Double longitude;
    private String status;
    private String closedAt;
    private String assignedOfficer;
    private String remarks;
}