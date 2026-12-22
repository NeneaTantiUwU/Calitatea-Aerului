import pg from 'pg';
import { afterEach, expect, it } from 'vitest';
import { createApp } from '../src/server.js';

let server, pool;
afterEach(async () => {
  await new Promise((done) => (server ? server.close(done) : done()));
  await pool?.end();
});

async function health(connectionString) {
  pool = new pg.Pool({ connectionString, connectionTimeoutMillis: 1000 });
  server = await new Promise((done) => { const s = createApp(pool).listen(0, () => done(s)); });
  const response = await fetch(`http://localhost:${server.address().port}/health`);
  return { status: response.status, body: await response.json() };
}

it('/health răspunde 200 când baza de date merge', async () => {
  expect(await health(process.env.TEST_DATABASE_URL)).toEqual({ status: 200, body: { status: 'ok' } });
});

it('/health răspunde 503, fără detalii interne, când baza de date nu merge', async () => {
  expect(await health('postgres://postgres:secret@localhost:1/nimic')).toEqual({ status: 503, body: { status: 'error' } });
});
