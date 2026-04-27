package com.devanshu.crimeops_backend.controller;

import com.devanshu.crimeops_backend.dto.AnalysisResponseDTO;
import com.devanshu.crimeops_backend.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalysisController {

    private final AnalysisService analysisService;

    // POST /api/analysis/run — trigger the brain manually
    @PostMapping("/run")
    public ResponseEntity<AnalysisResponseDTO> runAnalysis() {
        return ResponseEntity.ok(analysisService.runAnalysis());
    }

    // GET /api/analysis/zones — get current analysis zones
    @GetMapping("/zones")
    public ResponseEntity<AnalysisResponseDTO> getZones() {
        return ResponseEntity.ok(analysisService.getZones());
    }
}