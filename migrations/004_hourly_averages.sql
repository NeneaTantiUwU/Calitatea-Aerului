-- Mediile pe oră, calculate din timp (D-016). O oră fără destule date are rând, dar media e goală.
CREATE TABLE hourly_averages (
  sensor_id integer NOT NULL REFERENCES sensors (id),
  pollutant text NOT NULL CHECK (pollutant IN ('PM2.5', 'PM10')),
  hour      timestamptz NOT NULL, -- începutul orei
  average   numeric,              -- µg/m³; gol = date prea puține
  coverage  smallint NOT NULL CHECK (coverage BETWEEN 0 AND 100), -- cât din oră e acoperit, în procente
  suspect   integer NOT NULL,     -- măsurători suspecte, care nu au intrat în medie
  PRIMARY KEY (sensor_id, pollutant, hour)
);
