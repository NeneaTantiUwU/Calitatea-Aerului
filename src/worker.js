import { setTimeout as sleep } from 'node:timers/promises';
import pg from 'pg';
import { workerConfig } from './config.js';
import { ingestSource } from './ingest.js';
import { openMeteo } from './sources/open-meteo.js';
import { sensorCommunity } from './sources/sensor-community.js';

const HOUR_MS = 3_600_000;

const config = workerConfig(process.env);
const pool = new pg.Pool({ connectionString: config.databaseUrl });
pool.on('error', (error) => console.error('Conexiune pierdută cu baza de date:', error.message));

const stop = new AbortController();
for (const signal of ['SIGTERM', 'SIGINT']) process.on(signal, () => stop.abort());

const log = (message) => console.log(new Date().toISOString(), message);

/** Preia o sursă la nesfârșit. Fiecare sursă are bucla ei, deci una blocată nu o ține pe loc pe cealaltă. */
async function run(source, intervalMs) {
  while (!stop.signal.aborted) {
    try {
      for (const { sensorId, saved, changed, error } of await ingestSource(pool, source, config)) {
        log(`${source.name} ${sensorId}: ${error ? `eroare: ${error}` : `${saved} noi, ${changed} schimbate`}`);
      }
    } catch (error) {
      log(`${source.name}: preluarea a eșuat, reîncerc la următoarea rulare: ${error.message}`);
    }
    await sleep(intervalMs, undefined, { signal: stop.signal }).catch(() => {});
  }
}

if (config.enabled) {
  await Promise.all([run(sensorCommunity, config.intervalMs), run(openMeteo, HOUR_MS)]);
} else {
  log('Preluarea e oprită (INGEST_ENABLED)');
  await sleep(2 ** 31 - 1, undefined, { signal: stop.signal }).catch(() => {});
}
await pool.end();
