import { describe, expect, it } from 'vitest';
import { serverConfig, workerConfig } from '../src/config.js';

const env = {
  DATABASE_URL: 'postgres://x',
  SENSOR_COMMUNITY_BASE_URL: 'https://example.test/v1',
  HTTP_USER_AGENT: 'test-agent',
  HTTP_TIMEOUT_SECONDS: '10',
  INGEST_ENABLED: 'true',
  INGEST_INTERVAL_MINUTES: '3',
};

describe('config', () => {
  it('citește setările worker-ului', () => {
    expect(workerConfig(env)).toEqual({
      databaseUrl: 'postgres://x',
      baseUrl: 'https://example.test/v1',
      userAgent: 'test-agent',
      timeoutMs: 10_000,
      enabled: true,
      intervalMs: 180_000,
    });
  });

  it.each(Object.keys(env))('refuză să pornească fără %s', (name) => {
    expect(() => workerConfig({ ...env, [name]: '' })).toThrow(name);
  });

  it.each(['0', '-3', 'abc'])('refuză intervalul %s', (value) => {
    expect(() => workerConfig({ ...env, INGEST_INTERVAL_MINUTES: value })).toThrow('INGEST_INTERVAL_MINUTES');
  });

  it('serverul cere DATABASE_URL și PORT', () => {
    expect(serverConfig({ DATABASE_URL: 'postgres://x', PORT: '3000' })).toEqual({ databaseUrl: 'postgres://x', port: 3000 });
    expect(() => serverConfig({ PORT: '3000' })).toThrow('DATABASE_URL');
  });
});
