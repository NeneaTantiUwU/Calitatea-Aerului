/** Citește setările din variabilele de mediu. Dacă lipsește una, programul nu pornește. */

function required(env, name) {
  const value = env[name];
  if (!value) throw new Error(`Lipsește variabila de mediu ${name}`);
  return value;
}

function positiveNumber(env, name) {
  const value = Number(required(env, name));
  if (!Number.isFinite(value) || value <= 0) throw new Error(`${name} trebuie să fie un număr mai mare ca 0`);
  return value;
}

export function databaseUrl(env) {
  return required(env, 'DATABASE_URL');
}

export function serverConfig(env) {
  return { databaseUrl: databaseUrl(env), port: positiveNumber(env, 'PORT') };
}

export function workerConfig(env) {
  return {
    databaseUrl: databaseUrl(env),
    baseUrl: required(env, 'SENSOR_COMMUNITY_BASE_URL'),
    userAgent: required(env, 'HTTP_USER_AGENT'),
    timeoutMs: positiveNumber(env, 'HTTP_TIMEOUT_SECONDS') * 1000,
    enabled: required(env, 'INGEST_ENABLED') === 'true',
    intervalMs: positiveNumber(env, 'INGEST_INTERVAL_MINUTES') * 60_000,
  };
}
