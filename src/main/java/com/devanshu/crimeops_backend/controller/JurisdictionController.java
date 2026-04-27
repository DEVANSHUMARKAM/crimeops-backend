package com.devanshu.crimeops_backend.controller;

import com.devanshu.crimeops_backend.repository.JurisdictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/jurisdictions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JurisdictionController {

    private final JurisdictionRepository jurisdictionRepository;

    @GetMapping("/stats")
    public ResponseEntity<List<Map<String, Object>>> getStats() {
        List<Object[]> rows = jurisdictionRepository.getJurisdictionStats();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",              row[0]);
            map.put("name",            row[1]);
            map.put("shortName",       row[2]);
            map.put("totalCrimes",     row[3]);
            map.put("openCrimes",      row[4]);
            map.put("closedCrimes",    row[5]);
            map.put("primaryCrimeType", row[6]);
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<?> getAllJurisdictions() {
        return ResponseEntity.ok(jurisdictionRepository.findAll()
                .stream()
                .map(j -> Map.of(
                        "id", j.getId(),
                        "name", j.getName(),
                        "shortName", j.getShortName()
                ))
                .toList());
    }
}