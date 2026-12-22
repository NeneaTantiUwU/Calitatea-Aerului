/**
 * Salvează măsurătorile și întoarce câte sunt noi și câte s-au schimbat.
 * Dacă ora există deja cu altă valoare, rămâne ultima primită (D-012).
 */
export async function saveMeasurements(pool, sensorId, measurements) {
  // Postgres refuză să actualizeze același rând de două ori într-o comandă, deci scoatem dublurile aici.
  const unique = [...new Map(measurements.map((m) => [`${m.pollutant} ${m.measuredAt.getTime()}`, m])).values()];
  const { rows } = await pool.query(
    `INSERT INTO measurements (sensor_id, pollutant, value, measured_at)
     SELECT $1, * FROM unnest($2::text[], $3::numeric[], $4::timestamptz[])
     ON CONFLICT (sensor_id, pollutant, measured_at) DO UPDATE
       SET value = EXCLUDED.value, changed_at = now()
       WHERE measurements.value <> EXCLUDED.value
     RETURNING changed_at IS NULL AS is_new`,
    [
      sensorId,
      unique.map((m) => m.pollutant),
      unique.map((m) => m.value),
      unique.map((m) => m.measuredAt),
    ],
  );
  const saved = rows.filter((row) => row.is_new).length;
  return { saved, changed: rows.length - saved };
}

/**
 * Preia datele tuturor senzorilor activi ai unei surse, pe rând, și scrie fiecare încercare
 * în jurnal. Eroarea unuia nu îi oprește pe ceilalți.
 */
export async function ingestSource(pool, source, config, fetch) {
  const { rows: sensors } = await pool.query(
    'SELECT id, latitude, longitude FROM sensors WHERE active AND source = $1 ORDER BY id',
    [source.name],
  );
  const results = [];
  for (const sensor of sensors) {
    const startedAt = new Date();
    let result;
    try {
      result = await saveMeasurements(pool, sensor.id, await source.fetchMeasurements(sensor, config, fetch));
    } catch (error) {
      result = { saved: 0, changed: 0, error: error.message };
    }
    await pool.query(
      'INSERT INTO ingestion_runs (sensor_id, started_at, saved, changed, error) VALUES ($1, $2, $3, $4, $5)',
      [sensor.id, startedAt, result.saved, result.changed, result.error],
    );
    results.push({ sensorId: sensor.id, ...result });
  }
  return results;
}
