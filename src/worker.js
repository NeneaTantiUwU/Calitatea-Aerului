import { setTimeout as sleep } from 'node:timers/promises';
import pg from 'pg';
import { workerConfig } from './config.js';
import { ingestAll } from './ingest.js';

const config = workerConfig(process.env);
const pool = new pg.Pool({ connectionString: config.databaseUrl });
pool.on('error', (error) => console.error('Conexiune pierdută cu baza de date:', error.message));

const stop = new AbortController();
for (const signal of ['SIGTERM', 'SIGINT']) process.on(signal, () => stop.abort());

const log = (message) => console.log(new Date().toISOString(), message);

while (!stop.signal.aborted) {
  if (config.enabled) {
    try {
      for (const { sensorId, saved, error } of await ingestAll(pool, config)) {
        log(error ? `senzor ${sensorId}: eroare: ${error}` : `senzor ${sensorId}: ${saved} măsurători noi`);
      }
    } catch (error) {
      log(`Preluarea a eșuat, reîncerc la următoarea rulare: ${error.message}`);
    }
  } else {
    log('Preluarea e oprită (INGEST_ENABLED)');
  }
  await sleep(config.intervalMs, undefined, { signal: stop.signal }).catch(() => {});
}
await pool.end();
