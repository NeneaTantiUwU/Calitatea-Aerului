import { setTimeout as sleep } from 'node:timers/promises';

const ATTEMPTS = 3;

/** O cerere greșită (4xx) rămâne greșită; 429 înseamnă „prea multe cereri”, deci merită reîncercată. */
const isPermanent = (status) => status >= 400 && status < 500 && status !== 429;

/** Cere un JSON. La o eroare temporară încearcă de cel mult 3 ori, cu pauze de 1 s, apoi 2 s. */
export async function getJson(url, { userAgent, timeoutMs, retryDelayMs = 1000 }, fetch = globalThis.fetch) {
  for (let attempt = 1; ; attempt++) {
    let permanent = false;
    try {
      const response = await fetch(url, {
        headers: { 'User-Agent': userAgent },
        signal: AbortSignal.timeout(timeoutMs),
      });
      if (response.ok) return await response.json();
      permanent = isPermanent(response.status);
      throw new Error(`HTTP ${response.status}`);
    } catch (error) {
      if (permanent || attempt === ATTEMPTS) throw error;
    }
    await sleep(retryDelayMs * 2 ** (attempt - 1));
  }
}
