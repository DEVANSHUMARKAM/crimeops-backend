package com.devanshu.crimeops_backend.service;

import com.devanshu.crimeops_backend.dto.CrimeRequestDTO;
import com.devanshu.crimeops_backend.dto.CrimeResponseDTO;
import com.devanshu.crimeops_backend.model.Crime;
import com.devanshu.crimeops_backend.repository.CrimeRepository;
import com.devanshu.crimeops_backend.repository.JurisdictionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrimeService {

    private final CrimeRepository crimeRepository;

    private final GeometryFactory geometryFactory =
            new GeometryFactory(new PrecisionModel(), 4326);

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");



    private final JurisdictionRepository jurisdictionRepository;

    public CrimeResponseDTO saveCrime(CrimeRequestDTO request) {
        Crime crime = new Crime();
        crime.setCrimeType(request.getCrimeType());
        crime.setDescription(request.getDescription());
        crime.setReportedBy(request.getReportedBy());
        crime.setOccurredAt(LocalDateTime.parse(request.getOccurredAt(), FORMATTER));
        crime.setStatus(request.getStatus() != null ? request.getStatus().toUpperCase() : "OPEN");
        if (request.getClosedAt() != null && !request.getClosedAt().isEmpty()) {
            crime.setClosedAt(LocalDateTime.parse(request.getClosedAt(), FORMATTER));
        }
        if (request.getAssignedOfficer() != null) crime.setAssignedOfficer(request.getAssignedOfficer());
        if (request.getRemarks() != null) crime.setRemarks(request.getRemarks());

        Point point = geometryFactory.createPoint(
                new Coordinate(request.getLongitude(), request.getLatitude()));
        crime.setLocation(point);

        // ── Auto-assign jurisdiction ──────────────────────────────────────────
        jurisdictionRepository.findByPoint(request.getLatitude(), request.getLongitude())
                .ifPresent(j -> {
                    crime.setJurisdictionId(j.getId());
                    crime.setJurisdictionName(j.getName());
                    log.info("Jurisdiction assigned: {}", j.getName());
                });

        Crime saved = crimeRepository.save(crime);
        log.info("Crime saved: {}", saved.getCrimeType());
        return toResponseDTO(saved);
    }

    public List<CrimeResponseDTO> getAllCrimes() {
        return crimeRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<CrimeResponseDTO> getLastThirtyDays() {
        return crimeRepository.findAllLastThirtyDays()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }
//    private String categorize(String crimeType) {
//        if (crimeType == null) return "PATROL";
//        String type = crimeType.toLowerCase();
//        if (type.matches(".*(theft|burglary|vehicle theft|accident|pickpocket).*"))
//            return "CAMERA";
//        else if (type.matches(".*(assault|rape|murder|lynching|kidnap|robbery).*"))
//            return "KOBAN";
//        else
//            return "PATROL";
//    }

    private CrimeResponseDTO toResponseDTO(Crime crime) {
        CrimeResponseDTO dto = new CrimeResponseDTO();
        dto.setCrimeId(crime.getCrimeId());
        dto.setCaseNumber(crime.getCaseNumber());
        dto.setCrimeType(crime.getCrimeType());
        dto.setCategory(crime.getCategory());
        dto.setStatus(crime.getStatus());
        dto.setDescription(crime.getDescription());
        dto.setReportedBy(crime.getReportedBy());
        dto.setAssignedOfficer(crime.getAssignedOfficer());
        dto.setOccurredAt(crime.getOccurredAt());
        dto.setClosedAt(crime.getClosedAt());
        dto.setRemarks(crime.getRemarks());
        if (crime.getLocation() != null) {
            dto.setLatitude(crime.getLocation().getY());
            dto.setLongitude(crime.getLocation().getX());
        }
        return dto;
    }
}