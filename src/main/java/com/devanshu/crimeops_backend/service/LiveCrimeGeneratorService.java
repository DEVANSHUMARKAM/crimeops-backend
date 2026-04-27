package com.devanshu.crimeops_backend.service;

import com.devanshu.crimeops_backend.model.LiveCrime;
import com.devanshu.crimeops_backend.repository.JurisdictionRepository;
import com.devanshu.crimeops_backend.repository.LiveCrimeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class LiveCrimeGeneratorService {

    private final LiveCrimeRepository liveCrimeRepository;
    private final JurisdictionRepository jurisdictionRepository;

    private final GeometryFactory geometryFactory =
            new GeometryFactory(new PrecisionModel(), 4326);
    private final Random random = new Random();

    // Nagpur bounding box
    private static final double LAT_MIN = 21.06;
    private static final double LAT_MAX = 21.20;
    private static final double LNG_MIN = 78.99;
    private static final double LNG_MAX = 79.16;

    private static final List<String[]> CRIME_POOL = List.of(
            new String[]{"theft",           "Mobile/wallet snatching near market area"},
            new String[]{"burglary",        "House break-in reported, valuables stolen"},
            new String[]{"accident",        "Road accident, vehicle collision reported"},
            new String[]{"assault",         "Physical assault, victim injured"},
            new String[]{"robbery",         "Armed robbery at local shop"},
            new String[]{"vandalism",       "Public property vandalized near bus stop"},
            new String[]{"drug peddling",   "Drug dealing activity spotted near school"},
            new String[]{"murder",          "Murder reported, body found at location"},
            new String[]{"kidnapping",      "Kidnapping attempt reported"},
            new String[]{"pickpocketing",   "Pickpocket at crowded railway station"},
            new String[]{"mob lynching",    "Mob violence reported near chowk"},
            new String[]{"vehicle theft",   "Two-wheeler stolen from parking area"},
            new String[]{"chain snatching", "Chain snatching near temple area"},
            new String[]{"extortion",       "Extortion threat by shopkeeper"},
            new String[]{"fraud",           "Online fraud, victim lost money"}
    );

    // ── Runs every 60 seconds — generate live crime ───────────────────────
    @Scheduled(fixedRate = 60000)
    public void generateRandomCrime() {
        String[] crime = CRIME_POOL.get(random.nextInt(CRIME_POOL.size()));
        String crimeType   = crime[0];
        String description = crime[1];

        double lat = LAT_MIN + (LAT_MAX - LAT_MIN) * random.nextDouble();
        double lng = LNG_MIN + (LNG_MAX - LNG_MIN) * random.nextDouble();

        Point location = geometryFactory.createPoint(new Coordinate(lng, lat));

        LiveCrime liveCrime = new LiveCrime();
        liveCrime.setCrimeType(crimeType);
        liveCrime.setDescription(description);
        liveCrime.setOccurredAt(LocalDateTime.now());
        liveCrime.setOccurredDate(LocalDate.now());
        liveCrime.setIsNotified(false);
        liveCrime.setLocation(location);

        // ── Auto-assign jurisdiction ──────────────────────────────────
        String jurisdictionName = "Unknown Area";
        try {
            var jurisdiction = jurisdictionRepository.findByPoint(lat, lng);
            if (jurisdiction.isPresent()) {
                jurisdictionName = jurisdiction.get().getName();
            }
        } catch (Exception e) {
            log.warn("Could not assign jurisdiction: {}", e.getMessage());
        }
        liveCrime.setJurisdictionName(jurisdictionName);

        liveCrimeRepository.save(liveCrime);

        log.info("Live crime generated | Type: {} | Jurisdiction: {} | Lat: {} | Lng: {}",
                crimeType, jurisdictionName,
                String.format("%.4f", lat),
                String.format("%.4f", lng));
    }

    // ── Runs every day at midnight — clear previous day's data ───────────
    @Scheduled(cron = "0 0 0 * * *")
    public void clearPreviousDayData() {
        LocalDate today = LocalDate.now();
        long countBefore = liveCrimeRepository.count();

        liveCrimeRepository.deletePreviousDayCrimes(today);

        long countAfter = liveCrimeRepository.count();
        log.info("Daily cleanup complete | Removed: {} records | Today's crimes: {}",
                countBefore - countAfter, countAfter);
    }
}