import { describe, expect, it, vi } from 'vitest';
import { openMeteo, parseHourly } from '../src/sources/open-meteo.js';

const now = new Date('2026-12-22T10:30:00Z');
const body = (time, pm10, pm2_5) => ({ hourly: { time, pm10, pm2_5 } });
const short = (list) => list.map((m) => [m.pollutant, m.value, m.measuredAt.toISOString()]);

describe('parseHourly', () => {
  it('transformă fiecare oră în măsurători, cu ora în UTC', () => {
    const result = parseHourly(body(['2026-12-22T09:00', '2026-12-22T10:00'], [25.6, 23.7], [20.4, 19.6]), now);
    expect(short(result)).toEqual([
      ['PM10', 25.6, '2026-12-22T09:00:00.000Z'],
      ['PM2.5', 20.4, '2026-12-22T09:00:00.000Z'],
      ['PM10', 23.7, '2026-12-22T10:00:00.000Z'],
      ['PM2.5', 19.6, '2026-12-22T10:00:00.000Z'],
    ]);
  });

  it('sare peste orele viitoare, dar păstrează ora exactă de acum', () => {
    const at10 = new Date('2026-12-22T10:00:00Z');
    const result = parseHourly(body(['2026-12-22T10:00', '2026-12-22T11:00'], [1, 2], [3, 4]), at10);
    expect(result.map((m) => m.value)).toEqual([1, 3]);
  });

  it.each([null, undefined, -1, 'abc', ''])('sare peste valoarea %j, fără să o înlocuiască', (bad) => {
    const result = parseHourly(body(['2026-12-22T09:00'], [bad], [20.4]), now);
    expect(result.map((m) => m.pollutant)).toEqual(['PM2.5']);
  });

  it('acceptă zero', () => {
    expect(parseHourly(body(['2026-12-22T09:00'], [0], [null]), now)[0].value).toBe(0);
  });

  it.each([[{}], [null], [{ hourly: { time: ['2026-12-22T09:00'] } }]])('răspunsul %j e o eroare clară', (bad) => {
    expect(() => parseHourly(bad, now)).toThrow('Răspuns neașteptat');
  });
});

it('cere coordonatele punctului, ultimele 2 zile și ora UTC', async () => {
  const fetch = vi.fn(async () => Response.json(body(['2020-01-01T00:00'], [1], [2])));
  const config = { userAgent: 'test-agent', timeoutMs: 1000 };
  const result = await openMeteo.fetchMeasurements({ id: 1, latitude: '46.77000', longitude: '23.59000' }, config, fetch);
  expect(result).toHaveLength(2);
  const url = new URL(fetch.mock.calls[0][0]);
  expect(Object.fromEntries(url.searchParams)).toEqual({
    latitude: '46.77000', longitude: '23.59000', hourly: 'pm10,pm2_5', timezone: 'GMT', past_days: '2', forecast_days: '1',
  });
});
