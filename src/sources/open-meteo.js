import { getJson } from '../http.js';

const URL_BASE = 'https://air-quality-api.open-meteo.com/v1/air-quality';

/** Numele poluanților în API-ul Open-Meteo. */
const POLLUTANTS = { pm10: 'PM10', pm2_5: 'PM2.5' };

/** Transformă răspunsul în măsurători. Orele viitoare sunt prognoză, deci nu se salvează. */
export function parseHourly(body, now) {
  const hourly = body?.hourly;
  if (![hourly?.time, hourly?.pm10, hourly?.pm2_5].every(Array.isArray)) {
    throw new Error('Răspuns neașteptat de la Open-Meteo: lipsesc valorile orare');
  }

  const measurements = [];
  hourly.time.forEach((time, i) => {
    const measuredAt = new Date(`${time}Z`); // cerem timezone=GMT, iar ora vine fără marcaj
    if (!(measuredAt <= now)) return;
    for (const [name, pollutant] of Object.entries(POLLUTANTS)) {
      const value = hourly[name][i];
      if (Number.isFinite(value) && value >= 0) measurements.push({ pollutant, value, measuredAt });
    }
  });
  return measurements;
}

export const openMeteo = {
  name: 'Open-Meteo',

  /** Cere și ultimele 2 zile, ca să umple golurile rămase cât worker-ul a fost oprit. */
  async fetchMeasurements({ latitude, longitude }, config, fetch) {
    const query = new URLSearchParams({
      latitude, longitude, hourly: 'pm10,pm2_5', timezone: 'GMT', past_days: 2, forecast_days: 1,
    });
    return parseHourly(await getJson(`${URL_BASE}?${query}`, config, fetch), new Date());
  },
};
