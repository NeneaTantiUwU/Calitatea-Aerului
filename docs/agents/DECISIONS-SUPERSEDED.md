# Decisions superseded — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> Decisions that no longer apply. **Never obeyed**; read only to explain old code or a
> past choice. Each points to the entry that replaced it. `ledger-lint.py --fix`
> keeps this file in sync: superseded entries move here from `DECISIONS.md`, and
> their index lines move here from its index.
<!-- graffino-agentic:end -->

## Index
- D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric · _superseded-by D-011_

---

## D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric

- **Status:** superseded-by D-011
- **Date:** 2026-12-20
- **Rule:** Datele live vin de la senzorii Sensor.Community 93201,69696, 92577, 93198 din Cluj-Napoca. Referința oficială este stația EEA RO0075A (PM2.5, PM10), folosită pe istoric (ian–nov 2026).
- **Why:** EEA e sursa oficială, fără cheie, în µg/m³, dar datele pentru Cluj se opresc pe 23.11.2026.
- **Rejected:** OpenAQ (cere cheie API, nu trimite mail de confirmare inregistrare pe gmail); calitateaer.ro (incalcarea termenilor si conditiilor, nu pot intrerupe serverele cand colectez date).
- **Evidence:** DATA.md (Sursa 1 și Sursa 2, verificate 2026-12-20)
- **Source:** user · confidence high
