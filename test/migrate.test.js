import { afterAll, beforeAll, expect, it } from 'vitest';
import { migrate } from '../src/migrate.js';
import { emptyDatabase } from './db.js';

let pool;
beforeAll(async () => { pool = await emptyDatabase(); });
afterAll(() => pool.end());

it('creează punctele din D-011 (Open-Meteo și 4 senzori), iar a doua rulare nu schimbă nimic', async () => {
  await migrate(pool);
  await pool.query("INSERT INTO measurements (sensor_id, pollutant, value, measured_at) VALUES (93201, 'PM10', 1, now())");
  await migrate(pool);
  const sensors = await pool.query('SELECT id, source FROM sensors ORDER BY id');
  expect(sensors.rows).toEqual([
    { id: 1, source: 'Open-Meteo' },
    ...[69696, 92577, 93198, 93201].map((id) => ({ id, source: 'Sensor.Community' })),
  ]);
  expect((await pool.query('SELECT 1 FROM measurements')).rowCount).toBe(1);
});

it('două migrări pornite în același timp reușesc amândouă', async () => {
  await pool.query('DROP SCHEMA public CASCADE; CREATE SCHEMA public');
  await Promise.all([migrate(pool), migrate(pool)]);
  expect((await pool.query('SELECT 1 FROM sensors')).rowCount).toBe(5);
});
