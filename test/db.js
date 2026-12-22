import pg from 'pg';

/** Bază de date de test, golită complet. */
export async function emptyDatabase() {
  const pool = new pg.Pool({ connectionString: process.env.TEST_DATABASE_URL });
  await pool.query('DROP SCHEMA public CASCADE; CREATE SCHEMA public');
  return pool;
}
