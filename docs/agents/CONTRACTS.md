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

---

## Provided

## C-001 · API-ul web: punctele de date și starea serverului
- **Status:** approved
- **Date:** 2026-12-22
- **Routes:** `GET /api/sensors` și `GET /health`.
- **Interface:** `/api/sensors` întoarce o listă cu punctele active: `id`, `source`, `kind` (`measured` = măsurat de un senzor, `estimated` = estimat de model), `latitude`, `longitude` și `latest`, ultima valoare a fiecărui poluant (`pollutant`, `value` în µg/m³, `measuredAt` în UTC). Fără date, `latest` e o listă goală. `/health` întoarce 200 `{"status":"ok"}` sau 503 `{"status":"error"}` când baza de date nu merge.
- **Docs:** generate din cod, la `/swagger-ui.html` și `/v3/api-docs`
- **Consumers:** paginile aplicației (neconstruite încă)
- **Evidence:** server/src/main/java/ro/calitateaaerului/SensorController.java, HealthController.java; testele SensorApiTest și HealthTest
- **Source:** user · confidence high

## Consumed

_None yet._

## External

_None yet._
