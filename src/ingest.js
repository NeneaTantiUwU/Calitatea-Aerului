import { parseMeasurements } from './parse.js';

/** Cere de la Sensor.Community măsurătorile din ultimele 5 minute ale unui senzor. */
export async function fetchSensor(sensorId, { baseUrl, userAgent, timeoutMs }, fetch = globalThis.fetch) {
  const response = await fetch(`${baseUrl}/sensor/${sensorId}/`, {
    headers: { 'User-Agent': userAgent },
    signal: AbortSignal.timeout(timeoutMs),
  });
  if (!response.ok) throw new Error(`Sensor.Community a răspuns cu HTTP ${response.status}`);
  return response.json();
}

/** Salvează măsurătorile noi și întoarce câte au fost. Cele deja salvate se ignoră. */
export async function saveMeasurements(pool, sensorId, measurements) {
  if (measurements.length === 0) return 0;
  const result = await pool.query(
    `INSERT INTO measurements (sensor_id, pollutant, value, measured_at)
     SELECT $1, * FROM unnest($2::text[], $3::numeric[], $4::timestamptz[])
     ON CONFLICT DO NOTHING`,
    [
      sensorId,
      measurements.map((m) => m.pollutant),
      measurements.map((m) => m.value),
      measurements.map((m) => m.measuredAt),
    ],
  );
  return result.rowCount;
}

/** Preia datele tuturor senzorilor activi, pe rând. Eroarea unuia nu îi oprește pe ceilalți. */
export async function ingestAll(pool, config, fetch) {
  const { rows } = await pool.query('SELECT id FROM sensors WHERE active ORDER BY id');
  const results = [];
  for (const { id: sensorId } of rows) {
    try {
      const measurements = parseMeasurements(await fetchSensor(sensorId, config, fetch));
      results.push({ sensorId, saved: await saveMeasurements(pool, sensorId, measurements) });
    } catch (error) {
      results.push({ sensorId, error: error.message });
    }
  }
  return results;
}
