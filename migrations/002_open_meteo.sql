-- Open-Meteo dă o estimare din model pentru oraș (D-011), nu are ID-uri de senzori; 1 e ales de noi.
INSERT INTO sensors (id, type, latitude, longitude, source) VALUES
  (1, 'model CAMS', 46.77, 23.59, 'Open-Meteo');

-- Când a fost înlocuită valoarea cu una mai nouă de la sursă (D-012). Gol = neschimbată.
ALTER TABLE measurements ADD COLUMN changed_at timestamptz;

-- Jurnalul: un rând pentru fiecare senzor, la fiecare preluare.
CREATE TABLE ingestion_runs (
  id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  sensor_id   integer NOT NULL REFERENCES sensors (id),
  started_at  timestamptz NOT NULL,
  finished_at timestamptz NOT NULL DEFAULT now(),
  saved       integer NOT NULL,
  changed     integer NOT NULL,
  error       text -- gol = a reușit
);
