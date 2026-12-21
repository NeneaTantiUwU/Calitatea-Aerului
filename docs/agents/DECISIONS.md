# Decisions — calitatea-aerului

<!-- graffino-agentic:begin v1 -->

> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).

<!-- graffino-agentic:end -->

## Index

- D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric

---

## D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric

- **Status:** approved
- **Date:** 2026-12-20
- **Rule:** Datele live vin de la senzorii Sensor.Community 93201,69696, 92577, 93198 din Cluj-Napoca. Referința oficială este stația EEA RO0075A (PM2.5, PM10), folosită pe istoric (ian–nov 2026).
- **Why:** EEA e sursa oficială, fără cheie, în µg/m³, dar datele pentru Cluj se opresc pe 23.11.2026.
- **Rejected:** OpenAQ (cere cheie API, nu trimite mail de confirmare inregistrare pe gmail); calitateaer.ro (incalcarea termenilor si conditiilor, nu pot intrerupe serverele cand colectez date).
- **Evidence:** DATA.md (Sursa 1 și Sursa 2, verificate 2026-12-20)
- **Source:** user · confidence high
