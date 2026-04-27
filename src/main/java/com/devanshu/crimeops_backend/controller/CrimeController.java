package com.devanshu.crimeops_backend.controller;

import com.devanshu.crimeops_backend.dto.CrimeRequestDTO;
import com.devanshu.crimeops_backend.dto.CrimeResponseDTO;
import com.devanshu.crimeops_backend.service.CrimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crimes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CrimeController {

    private final CrimeService crimeService;

    // POST /api/crimes — Add a new crime
    @PostMapping
    public ResponseEntity<CrimeResponseDTO> addCrime(@RequestBody CrimeRequestDTO request) {
        CrimeResponseDTO response = crimeService.saveCrime(request);
        return ResponseEntity.ok(response);
    }

    // GET /api/crimes — Get all crimes
    @GetMapping
    public ResponseEntity<List<CrimeResponseDTO>> getAllCrimes() {
        return ResponseEntity.ok(crimeService.getAllCrimes());
    }

    // GET /api/crimes/last30days — Get crimes from last 30 days
    @GetMapping("/last30days")
    public ResponseEntity<List<CrimeResponseDTO>> getLast30Days() {
        return ResponseEntity.ok(crimeService.getLastThirtyDays());
    }
}