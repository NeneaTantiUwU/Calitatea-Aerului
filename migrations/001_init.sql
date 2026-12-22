CREATE TABLE sensors (
  id        integer PRIMARY KEY,
  type      text NOT NULL,
  latitude  numeric(8, 5) NOT NULL,
  longitude numeric(8, 5) NOT NULL,
  source    text NOT NULL,
  active    boolean NOT NULL DEFAULT true
);

CREATE TABLE measurements (
  sensor_id   integer NOT NULL REFERENCES sensors (id),
  pollutant   text NOT NULL CHECK (pollutant IN ('PM2.5', 'PM10')),
  value       numeric NOT NULL CHECK (value >= 0), -- µg/m³
  measured_at timestamptz NOT NULL,
  saved_at    timestamptz NOT NULL DEFAULT now(),
  -- Aceeași măsurătoare primită de mai multe ori se salvează o singură dată.
  PRIMARY KEY (sensor_id, pollutant, measured_at)
);

-- Senzorii din D-001; coordonatele sunt cele din DATA.md.
INSERT INTO sensors (id, type, latitude, longitude, source) VALUES
  (93201, 'SPS30',  46.7671, 23.5964, 'Sensor.Community'),
  (69696, 'SDS011', 46.7732, 23.5897, 'Sensor.Community'),
  (92577, 'SDS011', 46.7722, 23.5859, 'Sensor.Community'),
  (93198, 'SPS30',  46.7540, 23.5940, 'Sensor.Community');
