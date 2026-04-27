CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Main crimes table
CREATE TABLE IF NOT EXISTS crimes_nagpur (
                                             crime_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crime_type      VARCHAR(50)  NOT NULL,
    category        VARCHAR(20),
    description     TEXT,
    reported_by     VARCHAR(150),
    occurred_at     TIMESTAMP    NOT NULL,
    created_at      TIMESTAMP    DEFAULT NOW(),
    location        GEOGRAPHY(POINT, 4326) NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_crimes_location
    ON crimes_nagpur USING GIST(location);
CREATE INDEX IF NOT EXISTS idx_crimes_type
    ON crimes_nagpur(crime_type);
CREATE INDEX IF NOT EXISTS idx_crimes_category
    ON crimes_nagpur(category);

-- Live crimes (random generator every 60s)
CREATE TABLE IF NOT EXISTS live_crimes (
                                           id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crime_type      VARCHAR(50)  NOT NULL,
    description     TEXT,
    occurred_at     TIMESTAMP    DEFAULT NOW(),
    is_notified     BOOLEAN      DEFAULT FALSE,
    location        GEOGRAPHY(POINT, 4326) NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_live_location
    ON live_crimes USING GIST(location);

-- Analysis zones (brain output)
CREATE TABLE IF NOT EXISTS analysis_zones (
                                              zone_id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    zone_type       VARCHAR(20)  NOT NULL,
    center_lat      DOUBLE PRECISION NOT NULL,
    center_lng      DOUBLE PRECISION NOT NULL,
    radius_meters   DOUBLE PRECISION NOT NULL,
    crime_count     INT,
    dominant_crime  VARCHAR(50),
    center_point    GEOGRAPHY(POINT, 4326),
    analyzed_at     TIMESTAMP    DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_zones_type
    ON analysis_zones(zone_type);
CREATE INDEX IF NOT EXISTS idx_zones_center
    ON analysis_zones USING GIST(center_point);

-- Cities table
CREATE TABLE IF NOT EXISTS cities (
                                      city_id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100) UNIQUE NOT NULL,
    state           VARCHAR(100),
    table_suffix    VARCHAR(50)  UNIQUE NOT NULL
    );

INSERT INTO cities(name, state, table_suffix)
VALUES ('Nagpur', 'Maharashtra', 'nagpur')
    ON CONFLICT DO NOTHING;