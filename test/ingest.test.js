import { afterAll, beforeAll, beforeEach, describe, expect, it, vi } from 'vitest';
import { ingestSource, saveMeasurements } from '../src/ingest.js';
import { migrate } from '../src/migrate.js';
import { openMeteo } from '../src/sources/open-meteo.js';
import { fetchSensor, sensorCommunity } from '../src/sources/sensor-community.js';
import { emptyDatabase } from './db.js';

const config = { baseUrl: 'https://example.test/v1', userAgent: 'test-agent', timeoutMs: 1000, retryDelayMs: 1 };
const m = { pollutant: 'PM2.5', value: 12.5, measuredAt: new Date('2026-12-22T09:58:26Z') };
const body = [{ timestamp: '2026-12-22 09:58:26', sensordatavalues: [{ value_type: 'P1', value: '20' }, { value_type: 'P2', value: '10' }] }];
const hourly = (pm10) => ({ hourly: { time: ['2026-12-21T09:00'], pm10: [pm10], pm2_5: [5] } });

let pool;
beforeAll(async () => {
  pool = await emptyDatabase();
  await migrate(pool);
});
beforeEach(() => pool.query('TRUNCATE measurements, ingestion_runs'));
afterAll(() => pool.end());

const count = async () => (await pool.query('SELECT count(*)::int AS n FROM measurements')).rows[0].n;
const runs = async () => (await pool.query('SELECT sensor_id, saved, changed, error FROM ingestion_runs ORDER BY id')).rows;

describe('fetchSensor', () => {
  it('cere senzorul după ID și trimite User-Agent', async () => {
    const fetch = vi.fn(async () => Response.json(body));
    expect(await fetchSensor(93201, config, fetch)).toEqual(body);
    const [url, options] = fetch.mock.calls[0];
    expect(url).toBe('https://example.test/v1/sensor/93201/');
    expect(options.headers['User-Agent']).toBe('test-agent');
    expect(options.signal).toBeInstanceOf(AbortSignal);
  });

  it('un răspuns HTTP cu eroare e o eroare', async () => {
    await expect(fetchSensor(93201, config, async () => new Response('', { status: 503 }))).rejects.toThrow('503');
  });
});

describe('saveMeasurements', () => {
  it('aceeași măsurătoare de două ori se salvează o dată', async () => {
    expect(await saveMeasurements(pool, 93201, [m])).toEqual({ saved: 1, changed: 0 });
    expect(await saveMeasurements(pool, 93201, [m])).toEqual({ saved: 0, changed: 0 });
    expect(await count()).toBe(1);
  });

  it('10 salvări în paralel lasă un singur rând', async () => {
    const results = await Promise.all(Array.from({ length: 10 }, () => saveMeasurements(pool, 93201, [m])));
    expect(results.filter((r) => r.saved === 1)).toHaveLength(1);
    expect(await count()).toBe(1);
  });

  it('păstrează ora exactă în UTC', async () => {
    await saveMeasurements(pool, 93201, [m]);
    const { rows } = await pool.query('SELECT value::float, measured_at FROM measurements');
    expect(rows).toEqual([{ value: 12.5, measured_at: m.measuredAt }]);
  });

  it('lista goală nu salvează nimic', async () => {
    expect(await saveMeasurements(pool, 93201, [])).toEqual({ saved: 0, changed: 0 });
  });

  it('aceeași oră cu altă valoare: rămâne ultima, marcată ca schimbată (D-012)', async () => {
    await saveMeasurements(pool, 93201, [m]);
    expect(await saveMeasurements(pool, 93201, [{ ...m, value: 14 }])).toEqual({ saved: 0, changed: 1 });
    const { rows } = await pool.query('SELECT value::float, changed_at IS NOT NULL AS changed FROM measurements');
    expect(rows).toEqual([{ value: 14, changed: true }]);
  });

  it('aceeași oră de două ori în același răspuns: rămâne ultima (D-012)', async () => {
    expect(await saveMeasurements(pool, 93201, [m, { ...m, value: 14 }])).toEqual({ saved: 1, changed: 0 });
    expect((await pool.query('SELECT value::float FROM measurements')).rows).toEqual([{ value: 14 }]);
  });
});

describe('ingestSource', () => {
  it('un senzor cu eroare nu îi oprește pe ceilalți', async () => {
    const fetch = async (url) => {
      if (url.includes('93201')) throw new Error('API oprit');
      return Response.json(body);
    };
    const results = await ingestSource(pool, sensorCommunity, config, fetch);
    expect(results).toEqual([
      { sensorId: 69696, saved: 2, changed: 0 },
      { sensorId: 92577, saved: 2, changed: 0 },
      { sensorId: 93198, saved: 2, changed: 0 },
      { sensorId: 93201, saved: 0, changed: 0, error: 'API oprit' },
    ]);
    expect(await count()).toBe(6);
  });

  it('sare peste senzorii inactivi', async () => {
    await pool.query('UPDATE sensors SET active = false WHERE id = 93201');
    const results = await ingestSource(pool, sensorCommunity, config, async () => Response.json([]));
    await pool.query('UPDATE sensors SET active = true');
    expect(results.map((r) => r.sensorId)).toEqual([69696, 92577, 93198]);
  });

  it('fiecare sursă își cere doar propriile puncte', async () => {
    const results = await ingestSource(pool, openMeteo, config, async () => Response.json(hourly(8)));
    expect(results).toEqual([{ sensorId: 1, saved: 2, changed: 0 }]);
  });

  it('o sursă picată nu o blochează pe cealaltă', async () => {
    const fetch = async (url) => {
      if (url.startsWith(config.baseUrl)) throw new Error('API oprit');
      return Response.json(hourly(8));
    };
    const [sensors, model] = await Promise.all([
      ingestSource(pool, sensorCommunity, config, fetch),
      ingestSource(pool, openMeteo, config, fetch),
    ]);
    expect(sensors.every((r) => r.error === 'API oprit')).toBe(true);
    expect(model).toEqual([{ sensorId: 1, saved: 2, changed: 0 }]);
  });

  it('jurnalul arată ce s-a salvat, ce s-a schimbat și ce a eșuat', async () => {
    await ingestSource(pool, openMeteo, config, async () => Response.json(hourly(8)));
    await ingestSource(pool, openMeteo, config, async () => Response.json(hourly(9)));
    await ingestSource(pool, openMeteo, config, async () => new Response('', { status: 400 }));
    expect(await runs()).toEqual([
      { sensor_id: 1, saved: 2, changed: 0, error: null },
      { sensor_id: 1, saved: 0, changed: 1, error: null },
      { sensor_id: 1, saved: 0, changed: 0, error: 'HTTP 400' },
    ]);
  });
});
