import { describe, expect, it } from 'vitest';
import { parseMeasurements } from '../src/sources/sensor-community.js';

const reading = (values, timestamp = '2026-12-22 09:58:26') => ({
  timestamp,
  sensor: { id: 93201 },
  sensordatavalues: Object.entries(values).map(([value_type, value]) => ({ value_type, value })),
});

describe('parseMeasurements', () => {
  it('P1 devine PM10, P2 devine PM2.5, restul se ignoră', () => {
    const result = parseMeasurements([reading({ P0: '24.61', P1: '26.16', P2: '26.09', P4: '26.14', TS: '0.49' })]);
    expect(result.map(({ pollutant, value }) => [pollutant, value])).toEqual([
      ['PM10', 26.16],
      ['PM2.5', 26.09],
    ]);
  });

  it('citește ora ca UTC, indiferent de fusul orar al calculatorului', () => {
    const [m] = parseMeasurements([reading({ P2: '10' })]);
    expect(m.measuredAt.toISOString()).toBe('2026-12-22T09:58:26.000Z');
  });

  it.each([['', 'gol'], [null, 'null'], [undefined, 'lipsă'], ['abc', 'text'], ['-1', 'negativ'], ['NaN', 'NaN'], ['Infinity', 'infinit']])(
    'respinge valoarea %j (%s), dar păstrează cealaltă valoare',
    (bad) => {
      const result = parseMeasurements([reading({ P1: bad, P2: '12.5' })]);
      expect(result.map((m) => [m.pollutant, m.value])).toEqual([['PM2.5', 12.5]]);
    },
  );

  it('acceptă zero, limita exactă', () => {
    expect(parseMeasurements([reading({ P2: '0' })])[0].value).toBe(0);
  });

  it.each(['', 'ieri', '2026-13-45 99:99:99', undefined])('respinge ora invalidă %j', (timestamp) => {
    const bad = { ...reading({ P2: '10' }), timestamp };
    expect(parseMeasurements([bad])).toEqual([]);
  });

  it('răspunsul gol nu produce eroare', () => {
    expect(parseMeasurements([])).toEqual([]);
  });

  it('un răspuns care nu e listă e o eroare clară', () => {
    expect(() => parseMeasurements({ detail: 'oops' })).toThrow('Răspuns neașteptat');
  });
});
