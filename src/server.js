import express from 'express';
import pg from 'pg';
import { serverConfig } from './config.js';

export function createApp(pool) {
  const app = express();
  app.disable('x-powered-by');

  app.get('/health', async (req, res) => {
    try {
      await pool.query('SELECT 1');
      res.json({ status: 'ok' });
    } catch (error) {
      console.error('/health:', error.message);
      res.status(503).json({ status: 'error' });
    }
  });

  return app;
}

if (import.meta.main) {
  const { databaseUrl, port } = serverConfig(process.env);
  const pool = new pg.Pool({ connectionString: databaseUrl, connectionTimeoutMillis: 3000 });
  pool.on('error', (error) => console.error('Conexiune pierdută cu baza de date:', error.message));

  const server = createApp(pool).listen(port, () => console.log(`Server pornit pe portul ${port}`));
  process.on('SIGTERM', () => server.close(() => pool.end()));
}
