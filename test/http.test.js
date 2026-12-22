import { describe, expect, it, vi } from 'vitest';
import { getJson } from '../src/http.js';

const config = { userAgent: 'test-agent', timeoutMs: 1000, retryDelayMs: 1 };
const status = (code) => new Response('', { status: code });

describe('getJson', () => {
  it.each([429, 500, 503])('după HTTP %i reîncearcă și întoarce răspunsul bun', async (code) => {
    const fetch = vi.fn().mockResolvedValueOnce(status(code)).mockResolvedValueOnce(Response.json({ ok: 1 }));
    expect(await getJson('https://example.test/', config, fetch)).toEqual({ ok: 1 });
    expect(fetch).toHaveBeenCalledTimes(2);
  });

  it('reîncearcă și după o eroare de rețea', async () => {
    const fetch = vi.fn().mockRejectedValueOnce(new Error('rețea')).mockResolvedValueOnce(Response.json({ ok: 1 }));
    expect(await getJson('https://example.test/', config, fetch)).toEqual({ ok: 1 });
  });

  it('se oprește după 3 încercări, cu ultima eroare', async () => {
    const fetch = vi.fn(async () => status(503));
    await expect(getJson('https://example.test/', config, fetch)).rejects.toThrow('HTTP 503');
    expect(fetch).toHaveBeenCalledTimes(3);
  });

  it.each([400, 404])('nu reîncearcă o cerere greșită (HTTP %i)', async (code) => {
    const fetch = vi.fn(async () => status(code));
    await expect(getJson('https://example.test/', config, fetch)).rejects.toThrow(`HTTP ${code}`);
    expect(fetch).toHaveBeenCalledTimes(1);
  });

  it('pauza se dublează la fiecare încercare', async () => {
    const times = [];
    const fetch = async () => { times.push(performance.now()); return status(503); };
    await getJson('https://example.test/', { ...config, retryDelayMs: 50 }, fetch).catch(() => {});
    expect(times[1] - times[0]).toBeGreaterThanOrEqual(45);
    expect(times[2] - times[1]).toBeGreaterThanOrEqual(95);
  });
});
