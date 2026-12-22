import { readdir, readFile } from 'node:fs/promises';
import pg from 'pg';
import { databaseUrl } from './config.js';

const FOLDER = new URL('../migrations/', import.meta.url);
const LOCK_ID = 20261222; // orice număr fix: ține a doua migrare în așteptare

/** Rulează, în ordine, fișierele SQL care nu au fost rulate încă. */
export async function migrate(pool) {
  const files = (await readdir(FOLDER)).filter((name) => name.endsWith('.sql')).sort();
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    await client.query('SELECT pg_advisory_xact_lock($1)', [LOCK_ID]);
    await client.query('CREATE TABLE IF NOT EXISTS migrations (name text PRIMARY KEY, run_at timestamptz NOT NULL DEFAULT now())');
    const done = new Set((await client.query('SELECT name FROM migrations')).rows.map((row) => row.name));
    for (const name of files.filter((file) => !done.has(file))) {
      await client.query(await readFile(new URL(name, FOLDER), 'utf8'));
      await client.query('INSERT INTO migrations (name) VALUES ($1)', [name]);
      console.log(`Migrare rulată: ${name}`);
    }
    await client.query('COMMIT');
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
}

if (import.meta.main) {
  const pool = new pg.Pool({ connectionString: databaseUrl(process.env) });
  try {
    await migrate(pool);
  } finally {
    await pool.end();
  }
}
