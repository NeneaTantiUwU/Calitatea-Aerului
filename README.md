# Calitatea aerului în Cluj-Napoca

Aplicație web care arată cum e aerul acum în Cluj-Napoca, pe înțelesul tuturor.
Proiect pentru Tehnologii Web II, ULBS.

**Stare:** în lucru. Sunt stabilite datele, scope-ul și tehnologiile; codul nu e scris încă.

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
| Stația EEA RO0075A | referință pe istoric, ianuarie–noiembrie 2026 | Date: ANPM, prin Agenția Europeană de Mediu (EEA), CC BY 4.0 |

Datele live vin de la senzori voluntari și nu sunt măsurători oficiale. Detalii, licențe
și restricții: [DATA.md](DATA.md).

## Tehnologii

Node.js cu Express, EJS, PostgreSQL, un worker Node.js pentru preluarea datelor, Vitest,
ESLint și Docker Compose (D-009). Comenzile de instalare și pornire se adaugă odată cu
primul cod.

## Documente

- [INTERVIEW.md](INTERVIEW.md): interviul cu utilizatorii
- [DATA.md](DATA.md): sursele de date
- [CONTEXT.md](CONTEXT.md): termenii proiectului
- [DECISIONS.md](docs/agents/DECISIONS.md): deciziile (D-)
- [OPEN-QUESTIONS.md](docs/agents/OPEN-QUESTIONS.md): ce nu e hotărât încă (Q-)
