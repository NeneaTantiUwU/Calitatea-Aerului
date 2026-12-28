# Calitatea aerului în Cluj-Napoca

Aplicație web care arată cum e aerul acum în Cluj-Napoca, pe înțelesul tuturor.
Proiect pentru Tehnologii Web II, ULBS.

**Stare:** în lucru. Worker-ul preia și salvează date din ambele surse, iar serverul are conturi cu două roluri; ecranele cu date nu există încă.

## Pentru cine

Adulți din Cluj-Napoca care ies la plimbare și vor să știe cum e aerul, fără cunoștințe
tehnice (D-002). Cerințele vin dintr-un interviu real: [INTERVIEW.md](INTERVIEW.md).

## Ce face

- **Arată calitatea actuală a aerului** într-un cerc colorat (verde, galben, roșu), cu
  scorul în mijloc, și evoluția pe parcursul zilei (D-003).
- **Explică și recomandă:** un click pe cerc deschide explicații și activitățile
  recomandate afară (D-003).
- **Arată aerul în locurile care contează:** locuința, parcurile din apropiere și
  locația curentă (D-004).
- **Trimite alerte** când poluarea depășește pragul ales. Fiecare utilizator își
  setează pragul, canalul și orele (D-005).
- **Merge mai departe când un senzor se oprește:** folosește cel mai apropiat senzor
  care funcționează și spune asta (D-006).
- **Arată sursa fiecărei măsurători** (D-007).

## Ce nu face

- Nu are reclame, grafice complicate sau termeni prea tehnici (D-008).
- Nu are funcții fără legătură cu poluarea și nu colectează date personale care nu sunt
  necesare (D-008).
- Nu afișează cauza poluării ca fapt: sursele de date nu o conțin (D-003).

## Date

| Sursa | Folosire | Atribuire |
| ----- | -------- | --------- |
| Sensor.Community, 4 senzori | date live | Date: Sensor.Community (senzori voluntari), licență DbCL v1.0 |
| Open-Meteo Air Quality | estimări orare din model, pentru tot orașul | Date: Open-Meteo.com, din prognoza CAMS (Copernicus), CC BY 4.0 |

Datele vin de la senzori voluntari și dintr-un model, deci nu sunt măsurători oficiale. Detalii, licențe
și restricții: [DATA.md](DATA.md).

## Cum se calculează mediile

Regulile sunt în D-016, iar codul în
[Averages.java](server/src/main/java/ro/calitateaaerului/Averages.java).

- Media unei ore e validă dacă avem măsurători în cel puțin 75% din ea.
- Media pe 24 de ore e validă cu cel puțin 18 ore bune.
- O oră fără destule date rămâne goală. Nu inventăm valori.
- Valorile suspecte se numără separat și nu intră în medie. Valoarea brută rămâne în baza de date.

## Tehnologii

Server web în Java simplu, fără framework, worker în Node.js pentru preluarea datelor,
PostgreSQL și Docker Compose (D-017). Teste cu JUnit la server și Vitest la worker.

## Pornire locală

Ai nevoie de Docker, iar pentru teste și de Node.js 26 și Java 25 (JDK).

```bash
cp .env.example .env            # apoi completează POSTGRES_PASSWORD
docker compose up -d            # baza de date, migrările, serverul și worker-ul
curl http://localhost:3000/health
curl http://localhost:3000/api/sensors
docker compose logs -f worker   # ce măsurători se salvează
```

Documentația API-ului: http://localhost:3000/v3/api-docs (format OpenAPI,
scrisă în [openapi.json](server/src/main/resources/openapi.json))

Conturi (D-014): creează unul la http://localhost:3000/register. Ca să devină administrator,
rulează comanda de mai jos cu emailul contului, apoi intră din nou în cont:

```bash
docker compose exec db psql -U postgres -d calitatea_aerului \
  -c "UPDATE users SET role = 'ADMIN' WHERE email = 'nume@exemplu.ro'"
```

Teste:

```bash
docker compose up -d --wait db-test
npm ci && npm test              # worker-ul
cd server && ./mvnw verify      # serverul
```

## Publicare

Adresa: https://aer-cluj.duckdns.org

Aplicația rulează pe un server, în spatele lui Caddy, care se ocupă de HTTPS. Pașii sunt în
[docs/DEPLOY.md](docs/DEPLOY.md), iar `scripts/smoke.sh https://adresa` verifică aplicația publicată.

## Documente

- [INTERVIEW.md](INTERVIEW.md): interviul cu utilizatorii
- [DATA.md](DATA.md): sursele de date
- [CONTEXT.md](CONTEXT.md): termenii proiectului
- [DECISIONS.md](docs/agents/DECISIONS.md): deciziile (D-)
- [OPEN-QUESTIONS.md](docs/agents/OPEN-QUESTIONS.md): ce nu e hotărât încă (Q-)
