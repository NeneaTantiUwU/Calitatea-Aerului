import { getJson } from '../http.js';

/** Numele poluanților în API-ul Sensor.Community. Celelalte valori (P0, P4, N1…) nu ne trebuie. */
const POLLUTANTS = { P1: 'PM10', P2: 'PM2.5' };

/** API-ul dă ora în UTC, fără marcaj: „2026-12-22 09:58:26” (DATA.md, Sursa 2, punctul 8). */
function parseTime(timestamp) {
  const time = new Date(`${String(timestamp).replace(' ', 'T')}Z`);
  return Number.isNaN(time.getTime()) ? null : time;
}

function parseValue(text) {
  if (text === null || text === undefined || text === '') return null;
  const value = Number(text);
  return Number.isFinite(value) && value >= 0 ? value : null;
}

/** Transformă răspunsul API în măsurători. Ce e invalid se ignoră. */
export function parseMeasurements(readings) {
  if (!Array.isArray(readings)) throw new Error('Răspuns neașteptat de la API: nu e o listă');

  const measurements = [];
  for (const reading of readings) {
    const measuredAt = parseTime(reading.timestamp);
    if (!measuredAt) continue;
    for (const { value_type, value: text } of reading.sensordatavalues ?? []) {
      const pollutant = POLLUTANTS[value_type];
      const value = parseValue(text);
      if (pollutant && value !== null) measurements.push({ pollutant, value, measuredAt });
    }
  }
  return measurements;
}

/** Cere măsurătorile din ultimele 5 minute ale unui senzor. */
export function fetchSensor(sensorId, config, fetch) {
  return getJson(`${config.baseUrl}/sensor/${sensorId}/`, config, fetch);
}

export const sensorCommunity = {
  name: 'Sensor.Community',

  async fetchMeasurements({ id }, config, fetch) {
    return parseMeasurements(await fetchSensor(id, config, fetch));
  },
};
