# Patterns — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Regula e o funcție pură, iar dublurile le oprește baza de date · candidate

---

## PATTERN-001 · Regula e o funcție pură, iar dublurile le oprește baza de date
- **Status:** candidate
- **Use when:** preluăm date dintr-o sursă externă.
- **How:** o funcție fără rețea și fără bază de date transformă răspunsul; o cheie unică și `ON CONFLICT` opresc dublurile (la altă valoare, D-012); un test cu `Promise.all` pe Postgres real verifică asta.
- **Example:** src/sources/open-meteo.js, src/ingest.js, test/ingest.test.js
- **Why:** două rulări în același timp ar salva altfel aceeași măsurătoare de două ori.
- **Source:** code · confidence high
