# Contracts — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> Promises across a boundary. **Provided:** this repo owns the contract; the text
> lives here only. **Consumed:** a link to the provider's entry plus the fields this
> repo relies on. **External:** what we rely on from a third-party service.
> Changing a provided contract is a PROPOSAL (AGENTS.md → The gate) and the plan
> lists the consumers' files too. Status: `approved` · `proposed` · `superseded-by`.
<!-- graffino-agentic:end -->

## Index
- C-001 · API-ul web: punctele de date și starea serverului · provided
- C-002 · API-ul web: mediile unui senzor · provided · _proposed_

---

## Provided

## C-001 · API-ul web: punctele de date și starea serverului
- **Status:** approved
- **Date:** 2026-12-22
- **Routes:** `GET /api/sensors` și `GET /health`.
- **Interface:** `/api/sensors` întoarce o listă cu punctele active: `id`, `source`, `kind` (`measured` = măsurat de un senzor, `estimated` = estimat de model), `latitude`, `longitude` și `latest`, ultima valoare a fiecărui poluant (`pollutant`, `value` în µg/m³, `measuredAt` în UTC). Fără date, `latest` e o listă goală. `/health` întoarce 200 `{"status":"ok"}` sau 503 `{"status":"error"}` când baza de date nu merge.
- **Docs:** `/v3/api-docs`, din server/src/main/resources/openapi.json
- **Consumers:** paginile aplicației (neconstruite încă)
- **Evidence:** server/src/main/java/ro/calitateaaerului/ApiHandlers.java; testele SensorApiTest și HealthTest
- **Source:** user · confidence high

## C-002 · API-ul web: mediile unui senzor
- **Status:** proposed
- **Date:** 2026-12-28
- **Routes:** `GET /api/sensors/{id}/averages?days=1`, unde `days` e 1, 7 sau 30.
- **Interface:** întoarce `sensorId`, `days` și `pollutants`. Fiecare poluant are `last24Hours` (`average`, `validHours`) și `hours`, câte un element pentru fiecare oră încheiată din perioadă: `hour` (începutul orei, UTC), `average`, `coverage` (procente), `suspect` (câte valori au fost scoase) și `last24Hours`. Mediile sunt în µg/m³, cu o zecimală, sau `null` când nu avem destule date (D-016). O perioadă greșită dă 400, iar un senzor necunoscut 404.
- **Docs:** `/v3/api-docs`, din server/src/main/resources/openapi.json
- **Consumers:** pagina senzorului și harta (neconstruite încă)
- **Evidence:** server/src/main/java/ro/calitateaaerului/AverageHandlers.java; testul AverageApiTest
- **Source:** user · confidence high

## Consumed

_None yet._

## External

_None yet._
