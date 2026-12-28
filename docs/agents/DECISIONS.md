# Decisions — calitatea-aerului

<!-- graffino-agentic:begin v1 -->

> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).

<!-- graffino-agentic:end -->

## Index
- D-002 · Utilizatorii: adulți din Cluj-Napoca care ies la plimbare
- D-003 · Ecranul principal: cerc colorat cu scor și evoluția pe zi
- D-004 · Locuri: locuința, parcurile apropiate, locația curentă
- D-005 · Fiecare utilizator își setează propriile alerte
- D-006 · Senzor oprit: folosim cel mai apropiat și spunem asta
- D-007 · Fiecare măsurătoare își arată sursa
- D-008 · Ce nu intră în aplicație
- D-010 · Scorul și culorile cercului: după indicele european
- D-011 · Surse de date: senzori Sensor.Community și Open-Meteo
- D-012 · Aceeași oră cu altă valoare: rămâne ultima
- D-014 · Conturi și roluri: utilizator și administrator
- D-015 · Găzduire: server Contabo, cu Docker Compose și Caddy
- D-016 · Medii: 75% din oră, 18 ore din 24, goluri vizibile, valori suspecte scoase
- D-017 · Tehnologii: server web în Java simplu, worker în JavaScript

---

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
- **Rule:** Lângă fiecare valoare apare sursa ei: senzor voluntar Sensor.Community sau estimare din model (Open-Meteo).
- **Why:** Persoana intervievată vrea să vadă sursa și are mai multă încredere în stațiile oficiale, iar datele noastre vin de la voluntari și dintr-un model (D-011).
- **Evidence:** INTERVIEW.md, răspunsul 12
- **Source:** user · confidence high

## D-008 · Ce nu intră în aplicație

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Fără reclame, grafice complicate, termeni prea tehnici, funcții fără legătură cu poluarea și fără colectarea datelor personale care nu sunt necesare.
- **Why:** Sunt lucrurile pe care persoana intervievată nu le vrea.
- **Evidence:** INTERVIEW.md, răspunsul 14
- **Source:** user · confidence high

## D-010 · Scorul și culorile cercului: după indicele european

- **Status:** approved
- **Date:** 2026-12-21
- **Rule:** Scorul e media pe ultima oră, în µg/m³, cu numele poluantului sub ea. Verde: PM2.5 până la 15 și PM10 până la 45. Galben: PM2.5 peste 15, până la 50, sau PM10 peste 45, până la 120. Roșu: PM2.5 peste 50 sau PM10 peste 120. Culoarea o dă poluantul cu nivelul mai rău, iar cercul îl arată pe acela.
- **Why:** Pragurile sunt cele din indicele european, actualizat după recomandările OMS din 2021 și calculat pe valori orare. Cele 6 niveluri sunt grupate în cele 3 culori cerute în interviu: verde (bun, acceptabil), galben (moderat), roșu (rău, foarte rău, extrem de rău).
- **Evidence:** EEA, Indicele european de calitate a aerului, https://airindex.eea.europa.eu/AQI/index.html (textul paginii citit prin motorul de căutare la 2026-12-21; pagina răspundea cu 503); INTERVIEW.md, răspunsul 7
- **Source:** user · confidence high
- **Confirmed:** 2026-12-22

## D-011 · Surse de date: senzori Sensor.Community și Open-Meteo
- **Status:** approved
- **Date:** 2026-12-22
- **Rule:** Aplicația colectează automat din două surse: senzorii Sensor.Community 93201, 69696, 92577 și 93198 din Cluj-Napoca și Open-Meteo Air Quality pentru Cluj-Napoca. Valorile Open-Meteo apar ca estimări din model, nu ca măsurători.
- **Why:** Fișa P06 cere minimum 2 surse colectate continuu. Datele EEA pentru Cluj s-au oprit pe 2026-11-23. Open-Meteo e în lista de surse din fișă, merge fără cheie și are date la zi.
- **Rejected:** EEA (fără date noi din 2026-11-23); OpenAQ (cere cheie API); calitateaer.ro (condițiile de utilizare, vezi D-001).
- **Evidence:** DATA.md (Sursa 1, Sursa 2 și „Surse verificate și nefolosite”)
- **Source:** user · confidence high

## D-012 · Aceeași oră cu altă valoare: rămâne ultima
- **Status:** approved
- **Date:** 2026-12-22
- **Rule:** Dacă o sursă trimite din nou aceeași oră cu altă valoare, păstrăm ultima valoare primită. Măsurătoarea reține când s-a schimbat (`changed_at`), iar jurnalul preluărilor (`ingestion_runs`) câte s-au schimbat.
- **Why:** Modelul Open-Meteo se recalculează cel puțin o dată pe zi, deci ultima valoare ar trebui să fie cea mai bună estimare. Schimbarea rămâne vizibilă, nu ascunsă.
- **Rejected:** păstrarea primei valori (regula de până acum): ar rămâne în bază estimări depășite.
- **Evidence:** src/ingest.js, migrations/002_open_meteo.sql, test/ingest.test.js
- **Source:** user · confidence high

## D-014 · Conturi și roluri: utilizator și administrator
- **Status:** approved
- **Date:** 2026-12-22
- **Rule:** Datele despre aer se văd fără cont. Contul are doar email și parolă, de minimum 10 caractere. Sunt două roluri. Utilizatorul are cont pentru setările lui (D-004, D-005). Administratorul, în plus, oprește și pornește senzori și vede jurnalul preluărilor. Rolul se verifică pe server. Contul nou e mereu utilizator; administratorul se numește direct în baza de date.
- **Why:** Fișa P06 cere minimum 2 roluri cu permisiuni diferite. Cerem doar emailul și parola pentru că nu colectăm date personale inutile (D-008). Numirea în baza de date înseamnă că nu există o parolă de administrator în cod.
- **Rejected:** cont obligatoriu pentru a vedea aerul: o piedică pentru cineva care vrea doar să iasă la plimbare (D-002).
- **Evidence:** migrations/003_users.sql, server/src/main/java/ro/calitateaaerului/Routes.java și WebServer.java, testele AccountTest și AdminTest
- **Source:** user · confidence high

## D-015 · Găzduire: server Contabo, cu Docker Compose și Caddy
- **Status:** approved
- **Date:** 2026-12-23
- **Rule:** Aplicația rulează pe un server Contabo din Uniunea Europeană, cu Ubuntu și același Docker Compose ca local. Caddy primește vizitatorii prin HTTPS și îi trimite la aplicație. Programele și baza de date nu se văd direct din internet. Pe același server va sta și proiectul din Runda 2.
- **Why:** Colectarea trebuie să meargă non-stop. Pe laptop s-a oprit de trei ori în prima zi, în total aproape 18 ore. Un singur server la aproape 8 € pe lună ține toate programele ambelor proiecte.
- **Rejected:** Render cu Neon: gratuit, site-ul adoarme după 15 minute fără vizite, programul de colectare nu are plan gratuit, iar baza de date are ore limitate; plătit, costă mai mult decât serverul. Hetzner și OVH: modelele ieftine nu erau disponibile pe 23 decembrie 2026.
- **Evidence:** deploy/Caddyfile, docs/DEPLOY.md, scripts/smoke.sh, testul ProxyTest
- **Source:** user · confidence high

## D-016 · Medii: 75% din oră, 18 ore din 24, goluri vizibile, valori suspecte scoase
- **Status:** approved
- **Date:** 2026-12-28
- **Rule:** Media unei ore e validă dacă avem măsurători în cel puțin 9 din cele 12 intervale de 5 minute (75%). Media pe 24 de ore e validă cu cel puțin 18 ore valide. O oră fără destule date rămâne goală și marcată; nu completăm valori. O valoare e suspectă dacă trece de 500 µg/m³ sau dacă e de peste 5 ori și cu peste 50 µg/m³ mai mare decât mediana celorlalți senzori din acea oră (minimum 2). Valorile suspecte rămân în baza de date și se numără, dar nu intră în medie. Cercul arată ultima oră (D-010), iar media pe 24 de ore apare separat.
- **Why:** Fișa P06 cere media glisantă pe 24 de ore, goluri marcate și valori aberante detectate. Numărăm intervale, nu măsurători, pentru că senzorii au ritmuri diferite: 93198 trimite cam 19 pe oră, ceilalți 23–24, deci un minim de 18 măsurători îi scotea 7 ore bune. Pragurile pentru valori suspecte sunt alegerea noastră, nu o regulă oficială.
- **Rejected:** completarea orelor lipsă prin interpolare: ar arăta ca măsurate valori pe care nu le avem.
- **Evidence:** server/src/main/java/ro/calitateaaerului/Averages.java, migrations/004_hourly_averages.sql, testele AveragesTest și AverageApiTest; verificat pe cele 22.216 măsurători colectate până la 2026-12-28
- **Source:** user · confidence high

## D-017 · Tehnologii: server web în Java simplu, worker în JavaScript
- **Status:** approved
- **Date:** 2026-12-28
- **Rule:** Serverul web e în Java 25 fără framework: serverul HTTP din Java, SQL direct prin JDBC și pagini HTML scrise de server, fără JavaScript. Are două biblioteci: driverul PostgreSQL și bcrypt pentru parole. Se construiește cu Maven și se testează cu JUnit pe Postgres real. Worker-ul care preia datele rămâne în JavaScript cu Node.js, testat cu Vitest și verificat cu ESLint. Baza de date e PostgreSQL. Local totul pornește cu Docker Compose.
- **Why:** Cerut de proprietarul proiectului. Codul se poate urmări de la cerere până la răspuns, fără părți ascunse într-un framework. Worker-ul merge și colectează datele cerute de fișa P06, deci nu se rescrie.
- **Rejected:** Java cu Spring Boot (D-013): face singur multe lucruri, deci e mai greu de explicat. În schimb, sesiunile, protecția formularelor și verificarea rolurilor sunt acum codul nostru, acoperit de teste.
- **Evidence:** server/, testele din server/src/test
- **Source:** user · confidence high
