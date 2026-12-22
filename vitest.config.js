import { defineConfig } from 'vitest/config';

export default defineConfig({
  test: {
    // Testele folosesc aceeași bază de date, deci fișierele rulează pe rând.
    fileParallelism: false,
    env: {
      TEST_DATABASE_URL:
        process.env.TEST_DATABASE_URL ?? 'postgres://postgres:test@localhost:5433/app_test',
    },
  },
});
