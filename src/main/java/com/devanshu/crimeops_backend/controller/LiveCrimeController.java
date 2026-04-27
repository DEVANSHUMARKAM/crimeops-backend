package com.devanshu.crimeops_backend.controller;

import com.devanshu.crimeops_backend.dto.LiveCrimeResponseDTO;
import com.devanshu.crimeops_backend.model.LiveCrime;
import com.devanshu.crimeops_backend.repository.LiveCrimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/live-crimes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LiveCrimeController {

    private final LiveCrimeRepository liveCrimeRepository;

    // All live crimes
    @GetMapping
    public ResponseEntity<List<LiveCrimeResponseDTO>> getAll() {
        return ResponseEntity.ok(
                liveCrimeRepository.findAll()
                        .stream().map(this::toDTO).toList()
        );
    }

    // Today's crimes only
    @GetMapping("/today")
    public ResponseEntity<List<LiveCrimeResponseDTO>> getToday() {
        return ResponseEntity.ok(
                liveCrimeRepository.findByOccurredDate(LocalDate.now())
                        .stream().map(this::toDTO).toList()
        );
    }

    // Unnotified alerts
    @GetMapping("/unnotified")
    public ResponseEntity<List<LiveCrimeResponseDTO>> getUnnotified() {
        return ResponseEntity.ok(
                liveCrimeRepository.findByIsNotifiedFalse()
                        .stream().map(this::toDTO).toList()
        );
    }

    // Mark as notified
    @PatchMapping("/{id}/notified")
    public ResponseEntity<Void> markNotified(@PathVariable String id) {
        liveCrimeRepository.findById(UUID.fromString(id)).ifPresent(crime -> {
            crime.setIsNotified(true);
            liveCrimeRepository.save(crime);
        });
        return ResponseEntity.ok().build();
    }

    private LiveCrimeResponseDTO toDTO(LiveCrime crime) {
        LiveCrimeResponseDTO dto = new LiveCrimeResponseDTO();
        dto.setId(crime.getId());
        dto.setCrimeType(crime.getCrimeType());
        dto.setDescription(crime.getDescription());
        dto.setOccurredAt(crime.getOccurredAt());
        dto.setIsNotified(crime.getIsNotified());
        dto.setJurisdictionName(crime.getJurisdictionName());
        if (crime.getLocation() != null) {
            dto.setLatitude(crime.getLocation().getY());
            dto.setLongitude(crime.getLocation().getX());
        }
        return dto;
    }
}