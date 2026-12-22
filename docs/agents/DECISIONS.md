# Decisions — calitatea-aerului

<!-- graffino-agentic:begin v1 -->

> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).

<!-- graffino-agentic:end -->

## Index

- D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric
- D-002 · Utilizatorii: adulți din Cluj-Napoca care ies la plimbare
- D-003 · Ecranul principal: cerc colorat cu scor și evoluția pe zi
- D-004 · Locuri: locuința, parcurile apropiate, locația curentă
- D-005 · Fiecare utilizator își setează propriile alerte
- D-006 · Senzor oprit: folosim cel mai apropiat și spunem asta
- D-007 · Fiecare măsurătoare își arată sursa
- D-008 · Ce nu intră în aplicație
- D-009 · Tehnologii: Node.js, Express, EJS, PostgreSQL
- D-010 · Scorul și culorile cercului: după indicele european

---

## D-001 · Surse de date: senzori Sensor.Community live, stația EEA ca referință pe istoric

- **Status:** approved
- **Date:** 2026-12-20
- **Rule:** Datele live vin de la senzorii Sensor.Community 93201,69696, 92577, 93198 din Cluj-Napoca. Referința oficială este stația EEA RO0075A (PM2.5, PM10), folosită pe istoric (ian–nov 2026).
- **Why:** EEA e sursa oficială, fără cheie, în µg/m³, dar datele pentru Cluj se opresc pe 23.11.2026.
- **Rejected:** OpenAQ (cere cheie API, nu trimite mail de confirmare inregistrare pe gmail); calitateaer.ro (incalcarea termenilor si conditiilor, nu pot intrerupe serverele cand colectez date).
- **Evidence:** DATA.md (Sursa 1 și Sursa 2, verificate 2026-12-20)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-22

## D-002 · Utilizatorii: adulți din Cluj-Napoca care ies la plimbare

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Aplicația e pentru adulți din Cluj-Napoca care ies la plimbare și vor să știe cum e aerul acum, fără cunoștințe tehnice.
- **Why:** Persoana intervievată se plimbă 30–40 de minute după muncă și în weekend, iar acum judecă aerul doar după miros și vizibilitate.
- **Evidence:** INTERVIEW.md, răspunsurile 2 și 3
- **Source:** user · confidence high

## D-003 · Ecranul principal: cerc colorat cu scor și evoluția pe zi

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Primul ecran arată calitatea actuală a aerului într-un cerc transparent, cu marginea groasă colorată (verde, galben, roșu) și scorul în mijloc, în aceeași culoare, plus evoluția pe parcursul zilei. Click pe cerc deschide explicații și activitățile recomandate afară.
- **Why:** Așa a descris persoana intervievată afișarea cea mai ușor de înțeles. Cauza poluării nu e în sursele din D-001, deci nu o afișăm ca fapt.
- **Evidence:** INTERVIEW.md, răspunsurile 6 și 7
- **Source:** user · confidence high

## D-004 · Locuri: locuința, parcurile apropiate, locația curentă

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Utilizatorul vede aerul pentru locuință, parcurile din apropiere și locația lui curentă, detectată automat.
- **Why:** Acestea sunt locurile cerute în interviu.
- **Evidence:** INTERVIEW.md, răspunsul 8
- **Source:** user · confidence high

## D-005 · Fiecare utilizator își setează propriile alerte

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Pragul, canalul și orele alertelor se setează din aplicație, separat pentru fiecare utilizator. Alerta pornește când poluarea depășește pragul setat.
- **Why:** Fiecare vrea să-și aleagă alertele, iar prea multe notificări deranjează. Valoarea implicită a pragului nu a fost dată în interviu și rămâne de stabilit.
- **Evidence:** INTERVIEW.md, răspunsurile 9, 10, 11 și 14
- **Source:** user · confidence high

## D-006 · Senzor oprit: folosim cel mai apropiat și spunem asta

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Când senzorul obișnuit nu mai trimite date, aplicația folosește cel mai apropiat senzor care funcționează, spune care e acela și că senzorul obișnuit nu funcționează.
- **Why:** Cerut în interviu; senzorii voluntari se pot opri oricând (DATA.md, Sursa 2, punctul 7). După câte ore un senzor e considerat oprit rămâne de stabilit.
- **Evidence:** INTERVIEW.md, răspunsul 13
- **Source:** user · confidence high

## D-007 · Fiecare măsurătoare își arată sursa

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Lângă fiecare valoare apare sursa ei: senzor voluntar Sensor.Community sau stație oficială (EEA).
- **Why:** Persoana intervievată vrea să vadă sursa și are mai multă încredere în stațiile oficiale, iar datele live vin de la voluntari (D-001).
- **Evidence:** INTERVIEW.md, răspunsul 12
- **Source:** user · confidence high
- **Confirmed:** 2026-12-22

## D-008 · Ce nu intră în aplicație

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Fără reclame, grafice complicate, termeni prea tehnici, funcții fără legătură cu poluarea și fără colectarea datelor personale care nu sunt necesare.
- **Why:** Sunt lucrurile pe care persoana intervievată nu le vrea.
- **Evidence:** INTERVIEW.md, răspunsul 14
- **Source:** user · confidence high

## D-009 · Tehnologii: Node.js, Express, EJS, PostgreSQL

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Totul e în JavaScript: server Node.js cu Express, pagini EJS cu JavaScript simplu și SVG, bază de date PostgreSQL cu SQL scris direct și un worker Node.js separat care preia datele. Testele rulează cu Vitest pe Postgres real, codul e verificat cu ESLint, iar local totul pornește cu Docker Compose.
- **Why:** Cunosc JavaScript și trebuie să pot explica și modifica codul fără AI la susținere. Laboratorul 2 cere în CI linter, teste pe Postgres real și `npm audit`.
- **Rejected:** Java cu Spring Boot (mai mult de învățat și tot cere JavaScript în pagină); React și Next.js (multe concepte noi pentru o aplicație cu puține ecrane).
- **Evidence:** cerințele din Laboratorul 2 (CI)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-22

## D-010 · Scorul și culorile cercului: după indicele european

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Scorul e media pe ultima oră, în µg/m³, cu numele poluantului sub ea. Verde: PM2.5 până la 15 și PM10 până la 45. Galben: PM2.5 peste 15, până la 50, sau PM10 peste 45, până la 120. Roșu: PM2.5 peste 50 sau PM10 peste 120. Culoarea o dă poluantul cu nivelul mai rău, iar cercul îl arată pe acela.
- **Why:** Pragurile sunt cele din indicele european, actualizat după recomandările OMS din 2021 și calculat pe valori orare. Cele 6 niveluri sunt grupate în cele 3 culori cerute în interviu: verde (bun, acceptabil), galben (moderat), roșu (rău, foarte rău, extrem de rău).
- **Evidence:** EEA, Indicele european de calitate a aerului, https://airindex.eea.europa.eu/AQI/index.html (textul paginii citit prin motorul de căutare la 2026-12-21; pagina răspundea cu 503); INTERVIEW.md, răspunsul 7
- **Source:** user · confidence high
- **Confirmed:** 2026-12-22
