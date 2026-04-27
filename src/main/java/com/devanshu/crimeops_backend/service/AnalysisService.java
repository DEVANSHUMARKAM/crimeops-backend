package com.devanshu.crimeops_backend.service;

import com.devanshu.crimeops_backend.dto.AnalysisResponseDTO;
import com.devanshu.crimeops_backend.model.AnalysisZone;
import com.devanshu.crimeops_backend.model.Crime;
import com.devanshu.crimeops_backend.repository.AnalysisZoneRepository;
import com.devanshu.crimeops_backend.repository.CrimeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisService {

    private final CrimeRepository crimeRepository;
    private final AnalysisZoneRepository analysisZoneRepository;

    private final GeometryFactory geometryFactory =
            new GeometryFactory(new PrecisionModel(), 4326);

    private static final double MIN_RADIUS = 150.0;
    private static final double MAX_RADIUS = 2000.0;

    // ── Smart Brain: Analyze crime using type + description + time ───────────
    public String smartCategorize(Crime crime) {
        String type = crime.getCrimeType() != null
                ? crime.getCrimeType().toLowerCase() : "";
        String desc = crime.getDescription() != null
                ? crime.getDescription().toLowerCase() : "";
        int hour = crime.getOccurredAt() != null
                ? crime.getOccurredAt().getHour() : 12;
        boolean isNight = hour >= 20 || hour <= 5;

        // ── KOBAN triggers (violent / serious crimes) ─────────────────────
        boolean isKoban = type.matches(".*(murder|assault|rape|lynching|kidnap|robbery).*")
                || desc.matches(".*(killed|stabbed|attacked|beaten|shot|kidnapped|molested|gang|mob|violent|serious|dead|body found).*");

        if (isKoban) return "KOBAN";

        // ── CAMERA triggers (property crimes + accidents) ─────────────────
        boolean isCamera = type.matches(".*(theft|burglary|accident|pickpocket|vehicle theft|snatch).*")
                || desc.matches(".*(stolen|snatched|break.in|broke into|vehicle|bike|car|mobile|wallet|cash|shop|store|accident|hit|collision).*");

        // Night time property crimes also need KOBAN presence
        if (isCamera && isNight) return "KOBAN";

        if (isCamera) return "CAMERA";

        // ── PATROL triggers (nuisance / drug / vandalism) ─────────────────
        boolean isPatrol = type.matches(".*(drug|vandal|trespass|nuisance|loiter|drunk|gambling|noise).*")
                || desc.matches(".*(drugs|peddling|dealing|vandalism|damaged|broken|graffiti|suspicious|loitering|drunk|illegal|gambling).*");

        if (isPatrol) return "PATROL";

        // ── Default based on time ─────────────────────────────────────────
        return isNight ? "KOBAN" : "PATROL";
    }

    @Transactional
    public AnalysisResponseDTO runAnalysis() {
        log.info("Starting smart crime analysis...");

        // Step 1 — Re-categorize all crimes using smart brain
        List<Crime> allCrimes = crimeRepository.findAllLastThirtyDays();
        for (Crime crime : allCrimes) {
            String smartCategory = smartCategorize(crime);
            crime.setCategory(smartCategory);
        }
        crimeRepository.saveAll(allCrimes);
        log.info("Re-categorized {} crimes using smart brain", allCrimes.size());

        // Step 2 — Clear old zones
        analysisZoneRepository.deleteAll();

        // Step 3 — Run PostGIS DBSCAN clustering
        List<Object[]> clusters = crimeRepository.findCrimeClusters();
        log.info("Found {} clusters", clusters.size());

        List<AnalysisZone> zones = new ArrayList<>();

        for (Object[] row : clusters) {
            try {
                Double centerLat   = toDouble(row[0]);
                Double centerLng   = toDouble(row[1]);
                Double radiusRaw   = toDouble(row[2]);
                Integer crimeCount = toInteger(row[3]);
                String category    = (String) row[4];
                String dominant    = (String) row[5];

                if (centerLat == null || centerLng == null) continue;

                double radius = radiusRaw == null ? MIN_RADIUS
                        : Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, radiusRaw));

                String zoneType = category != null ? category.toUpperCase() : "PATROL";

                Point centerPoint = geometryFactory.createPoint(
                        new Coordinate(centerLng, centerLat));

                AnalysisZone zone = new AnalysisZone();
                zone.setZoneType(zoneType);
                zone.setCenterLat(centerLat);
                zone.setCenterLng(centerLng);
                zone.setRadiusMeters(radius);
                zone.setCrimeCount(crimeCount);
                zone.setDominantCrime(dominant);
                zone.setCenterPoint(centerPoint);

                zones.add(zone);

            } catch (Exception e) {
                log.error("Cluster error: {}", e.getMessage());
            }
        }

        // Step 4 — Resolve overlaps: KOBAN beats PATROL
        List<AnalysisZone> resolved = resolveOverlaps(zones);

        analysisZoneRepository.saveAll(resolved);
        log.info("Analysis complete. {} zones saved.", resolved.size());

        return buildResponse(resolved);
    }

    // ── Overlap Resolution: if KOBAN overlaps PATROL → remove PATROL, grow KOBAN ──
    private List<AnalysisZone> resolveOverlaps(List<AnalysisZone> zones) {
        List<AnalysisZone> kobans  = zones.stream().filter(z -> "KOBAN".equals(z.getZoneType())).toList();
        List<AnalysisZone> patrols = new ArrayList<>(zones.stream().filter(z -> "PATROL".equals(z.getZoneType())).toList());
        List<AnalysisZone> cameras = zones.stream().filter(z -> "CAMERA".equals(z.getZoneType())).toList();

        List<AnalysisZone> toRemove = new ArrayList<>();

        for (AnalysisZone koban : kobans) {
            for (AnalysisZone patrol : patrols) {
                double distance = haversineDistance(
                        koban.getCenterLat(), koban.getCenterLng(),
                        patrol.getCenterLat(), patrol.getCenterLng()
                );
                double combinedRadius = koban.getRadiusMeters() + patrol.getRadiusMeters();

                if (distance < combinedRadius) {
                    // Overlap detected — remove patrol, grow koban
                    toRemove.add(patrol);
                    double newRadius = Math.min(
                            koban.getRadiusMeters() + patrol.getRadiusMeters() * 0.5,
                            MAX_RADIUS
                    );
                    koban.setRadiusMeters(newRadius);
                    log.info("Overlap resolved: KOBAN absorbed PATROL zone, new radius {}m", newRadius);
                }
            }
        }

        patrols.removeAll(toRemove);

        List<AnalysisZone> result = new ArrayList<>();
        result.addAll(kobans);
        result.addAll(cameras);
        result.addAll(patrols);
        return result;
    }

    // ── Haversine distance in meters ─────────────────────────────────────────
    private double haversineDistance(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public AnalysisResponseDTO getZones() {
        return buildResponse(analysisZoneRepository.findAll());
    }

    private AnalysisResponseDTO buildResponse(List<AnalysisZone> zones) {
        AnalysisResponseDTO response = new AnalysisResponseDTO();
        response.setTotalZones(zones.size());
        response.setCameraZones((int) zones.stream().filter(z -> "CAMERA".equals(z.getZoneType())).count());
        response.setKobanZones((int) zones.stream().filter(z -> "KOBAN".equals(z.getZoneType())).count());
        response.setPatrolZones((int) zones.stream().filter(z -> "PATROL".equals(z.getZoneType())).count());

        List<AnalysisResponseDTO.ZoneDTO> dtos = zones.stream().map(z -> {
            AnalysisResponseDTO.ZoneDTO dto = new AnalysisResponseDTO.ZoneDTO();
            dto.setZoneType(z.getZoneType());
            dto.setCenterLat(z.getCenterLat());
            dto.setCenterLng(z.getCenterLng());
            dto.setRadiusMeters(z.getRadiusMeters());
            dto.setCrimeCount(z.getCrimeCount());
            dto.setDominantCrime(z.getDominantCrime());
            return dto;
        }).toList();

        response.setZones(dtos);
        return response;
    }

    private Double toDouble(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Double d) return d;
        if (obj instanceof Number n) return n.doubleValue();
        return Double.parseDouble(obj.toString());
    }

    private Integer toInteger(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Integer i) return i;
        if (obj instanceof Number n) return n.intValue();
        return Integer.parseInt(obj.toString());
    }
}