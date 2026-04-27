package com.devanshu.crimeops_backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class AnalysisResponseDTO {
    private int totalZones;
    private int cameraZones;
    private int kobanZones;
    private int patrolZones;
    private List<ZoneDTO> zones;

    @Data
    public static class ZoneDTO {
        private String zoneType;
        private Double centerLat;
        private Double centerLng;
        private Double radiusMeters;
        private Integer crimeCount;
        private String dominantCrime;
    }
}