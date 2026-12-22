import { afterAll, beforeAll, beforeEach, describe, expect, it, vi } from 'vitest';
import { fetchSensor, ingestAll, saveMeasurements } from '../src/ingest.js';
import { migrate } from '../src/migrate.js';
import { emptyDatabase } from './db.js';

const config = { baseUrl: 'https://example.test/v1', userAgent: 'test-agent', timeoutMs: 1000 };
const m = { pollutant: 'PM2.5', value: 12.5, measuredAt: new Date('2026-12-22T09:58:26Z') };
const body = [{ timestamp: '2026-12-22 09:58:26', sensordatavalues: [{ value_type: 'P1', value: '20' }, { value_type: 'P2', value: '10' }] }];

let pool;
beforeAll(async () => {
  pool = await emptyDatabase();
  await migrate(pool);
});
beforeEach(() => pool.query('TRUNCATE measurements'));
afterAll(() => pool.end());

const count = async () => (await pool.query('SELECT count(*)::int AS n FROM measurements')).rows[0].n;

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
    expect(await saveMeasurements(pool, 93201, [m])).toBe(1);
    expect(await saveMeasurements(pool, 93201, [m])).toBe(0);
    expect(await count()).toBe(1);
  });

  it('10 salvări în paralel lasă un singur rând', async () => {
    const saved = await Promise.all(Array.from({ length: 10 }, () => saveMeasurements(pool, 93201, [m])));
    expect(saved.filter((n) => n === 1)).toHaveLength(1);
    expect(await count()).toBe(1);
  });

  it('păstrează ora exactă în UTC', async () => {
    await saveMeasurements(pool, 93201, [m]);
    const { rows } = await pool.query('SELECT value::float, measured_at FROM measurements');
    expect(rows).toEqual([{ value: 12.5, measured_at: m.measuredAt }]);
  });

  it('lista goală nu salvează nimic', async () => {
    expect(await saveMeasurements(pool, 93201, [])).toBe(0);
  });
});

describe('ingestAll', () => {
  it('un senzor cu eroare nu îi oprește pe ceilalți', async () => {
    const fetch = async (url) => {
      if (url.includes('93201')) throw new Error('API oprit');
      return Response.json(body);
    };
    const results = await ingestAll(pool, config, fetch);
    expect(results).toEqual([
      { sensorId: 69696, saved: 2 },
      { sensorId: 92577, saved: 2 },
      { sensorId: 93198, saved: 2 },
      { sensorId: 93201, error: 'API oprit' },
    ]);
    expect(await count()).toBe(6);
  });

  it('sare peste senzorii inactivi', async () => {
    await pool.query('UPDATE sensors SET active = false WHERE id = 93201');
    const results = await ingestAll(pool, config, async () => Response.json([]));
    await pool.query('UPDATE sensors SET active = true');
    expect(results.map((r) => r.sensorId)).toEqual([69696, 92577, 93198]);
  });
});
