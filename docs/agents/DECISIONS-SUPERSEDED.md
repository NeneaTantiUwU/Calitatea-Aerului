# Decisions superseded — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> Decisions that no longer apply. **Never obeyed**; read only to explain old code or a
> past choice. Each points to the entry that replaced it. `ledger-lint.py --fix`
> keeps this file in sync: superseded entries move here from `DECISIONS.md`, and
> their index lines move here from its index.
<!-- graffino-agentic:end -->

## Index
- D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric · _superseded-by D-011_
- D-009 · Tehnologii: Node.js, Express, EJS, PostgreSQL · _superseded-by D-013_
- D-013 · Tehnologii: server web în Java, worker și pagini în JavaScript · _superseded-by D-017_

---

## D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric

- **Status:** superseded-by D-011
- **Date:** 2026-12-20
- **Rule:** Datele live vin de la senzorii Sensor.Community 93201,69696, 92577, 93198 din Cluj-Napoca. Referința oficială este stația EEA RO0075A (PM2.5, PM10), folosită pe istoric (ian–nov 2026).
- **Why:** EEA e sursa oficială, fără cheie, în µg/m³, dar datele pentru Cluj se opresc pe 23.11.2026.
- **Rejected:** OpenAQ (cere cheie API, nu trimite mail de confirmare inregistrare pe gmail); calitateaer.ro (incalcarea termenilor si conditiilor, nu pot intrerupe serverele cand colectez date).
- **Evidence:** DATA.md (Sursa 1 și Sursa 2, verificate 2026-12-20)
- **Source:** user · confidence high

## D-009 · Tehnologii: Node.js, Express, EJS, PostgreSQL

- **Status:** superseded-by D-013
- **Date:** 2026-12-21
- **Rule:** Totul e în JavaScript: server Node.js cu Express, pagini EJS cu JavaScript simplu și SVG, bază de date PostgreSQL cu SQL scris direct și un worker Node.js separat care preia datele. Testele rulează cu Vitest pe Postgres real, codul e verificat cu ESLint, iar local totul pornește cu Docker Compose.
- **Why:** Cunosc JavaScript și trebuie să pot explica și modifica codul fără AI la susținere. Laboratorul 2 cere în CI linter, teste pe Postgres real și `npm audit`.
- **Rejected:** Java cu Spring Boot (mai mult de învățat și tot cere JavaScript în pagină); React și Next.js (multe concepte noi pentru o aplicație cu puține ecrane).
- **Evidence:** cerințele din Laboratorul 2 (CI)
- **Source:** user · confidence high

## D-013 · Tehnologii: server web în Java, worker și pagini în JavaScript
- **Status:** superseded-by D-017
- **Date:** 2026-12-22
- **Rule:** Serverul web (API, login, roluri, alerte, raport) e în Java cu Spring Boot. Worker-ul care preia datele rămâne în JavaScript cu Node.js, iar paginile folosesc JavaScript în browser. Baza de date e PostgreSQL, cu SQL scris direct. Worker-ul e testat cu Vitest pe Postgres real și verificat cu ESLint. Local totul pornește cu Docker Compose.
- **Why:** Știu JavaScript și vreau să înțeleg și concepte de Java, deci folosesc ambele limbaje. Worker-ul merge deja, are teste și colectează datele cerute de fișa P06, deci nu se rescrie. Serverul din Node.js are doar `/health`, deci schimbarea costă puțin acum.
- **Rejected:** totul în JavaScript (D-009): un singur limbaj, mai simplu, dar fără Java; totul în Java: ar însemna rescrierea worker-ului care merge.
- **Evidence:** server/ (serverul Java), src/worker.js; versiunile și bibliotecile: Q-012
- **Source:** user · confidence high
