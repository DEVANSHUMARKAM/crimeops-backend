package com.devanshu.crimeops_backend.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class LiveCrimeResponseDTO {
    private UUID id;
    private String crimeType;
    private String description;
    private LocalDateTime occurredAt;
    private Boolean isNotified;
    private String jurisdictionName;
    private Double latitude;
    private Double longitude;
}