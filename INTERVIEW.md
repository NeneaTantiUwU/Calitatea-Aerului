# Interviu

- Persoana (inițiale, vârsta aproximativă, ocupația): C.A., 25 - 30 ani, Inginer Software
- Orașul: Cluj Napoca
- Relația cu mine: verișoară (rudă)
- A participat și soțul (da/nu, inițiale): da, A.A.
- Data: 21/12/2026
- Canalul (față în față / telefon / email): telefon prin mesaje
- Durata: 4 ore
- Acord pentru folosirea răspunsurilor (da/nu, cum a fost dat): da

## Întrebări și răspunsuri

### 1. Când v-ați gândit ultima dată la calitatea aerului? Ce s-a întâmplat atunci?

**Răspuns:** "Am simțit un miros neplăcut sau fum, Am citit o știre despre poluare"

### 2. Cum aflați acum dacă aerul e bun sau rău afară?

**Răspuns:** "Îmi dau seama după miros sau senzație, Mă uit la cer și la vizibilitate"

### 3. Ce faceți afară în timpul săptămânii și în weekend?

**Răspuns:** "Ma plimb in general 30-40 minute dupa munca. In cursul saptamanii in general pe seara. In weekend incerc sa ma plimb in prima parte a zilei."

### 4. Ați schimbat vreodată un plan din cauza aerului sau a vremii? Ce ați făcut în loc?

**Răspuns:** "Nu am schimbat planul din cauza calitatii aerului. Am schimbat din cauza vremii si de obicei l-am amanat daca a fost posibil, altfel l-am anulat."

### 5. Ce faceți acasă când afară e aer urât: aerisiți, închideți geamurile, aveți purificator?

**Răspuns:** "Închid geamurile, Aerisesc mai puțin"

### 6. Dacă ați deschide o aplicație despre aer, ce ați vrea să vedeți prima dată pe ecran?

**Răspuns:** "Calitatea actuală a aerului, Evoluția calității aerului pe parcursul zilei"

### 7. Cum v-ar fi mai ușor să înțelegeți cât de poluat e aerul: o cifră, o culoare, un mesaj?

**Răspuns:** "Un cerc care sa aiba marginile ingrosate si colorate (rosu-galben-verde) in functie de poluare. In mijloc un scor (parametrul de masurare). Valoarea scorului in aceeasi culoare cu marginea cercului. Cercul sa fie transparent in interior. La un click pe cerc sa ma redirectioneze unde sa imi explice daca se stie cauza, ce activitati sunt recomandate sa fie facute afara, etc."

### 8. Ce locuri vă interesează: acasă, serviciul, parcul unde ieșiți, traseul de alergare? Cum le-ați alege în aplicație?

**Răspuns:** "Locuința, Parcurile din apropiere, Locația mea actuală, automat"

### 9. În ce situație ați vrea să fiți anunțați? Cum v-ați da seama că aerul e „prea rău”?

**Răspuns:** "Cand poluarea ar depasi un prag stabilit in aplicatie sau se intampla un eveniment grav care determina scaderea calitatii aerului (de exemplu: o explozie, eveniment nuclear, etc)."

### 10. Cum ați vrea să primiți anunțul (notificare, email, altfel) și la ce ore? Ce v-ar enerva?

**Răspuns:** "Nu m-ar enerva atat timp cat ele pot fi prestabilite si setate din aplicatie."

### 11. Ar trebui să primească alerta amândoi sau fiecare să-și aleagă singur?

**Răspuns:** "Fiecare își alege propriile alerte."

### 12. Datele vin de la senzori ieftini, puși de voluntari, și de la o stație oficială. Cât contează pentru voi de unde vin? Ce v-ar face să aveți încredere în ele?

**Răspuns:**"Vreau să văd sursa fiecărei măsurători, Am încredere mai mare în stațiile oficiale."

### 13. Dacă un senzor nu mai trimite date de câteva ore, cum ați vrea să vă spună aplicația?

**Răspuns:** "Sa foloseasca date de la cel mai apropiat senzor, sa mi se spuna care este acela si ca senzorul de la care ar fi trebuit sa primesc in mod normal nu functioneaza."

### 14. Ce n-ați vrea să facă aplicația sau ce nu vă interesează deloc?

**Răspuns:** "Prea multe notificări, Reclame, Grafice complicate, Colectarea excesivă a datelor personale, Funcții care nu au legătură cu poluarea, Informații prea tehnice și greu de înțeles."

## Ce schimb în aplicație după interviu

Deciziile sunt în [DECISIONS.md](docs/agents/DECISIONS.md), iar întrebările deschise în
[OPEN-QUESTIONS.md](docs/agents/OPEN-QUESTIONS.md).

- Răspunsurile 2 și 3 → D-002: aplicația e pentru adulți care ies la plimbare și acum
  judecă aerul după miros și vizibilitate.
- Răspunsurile 6 și 7 → D-003: primul ecran are cercul colorat cu scorul în mijloc și
  evoluția pe zi; click pe cerc deschide explicații și recomandări.
- Răspunsul 7 → D-010: cercul are trei culori, cu pragurile din indicele european.
- Răspunsul 8 → D-004: locuința, parcurile din apropiere și locația curentă.
- Răspunsurile 9, 10, 11 și 14 → D-005: fiecare își setează pragul, canalul și orele
  alertelor.
- Răspunsul 12 → D-007: fiecare măsurătoare își arată sursa.
- Răspunsul 13 → D-006: când un senzor se oprește, aplicația folosește cel mai apropiat
  și spune asta.
- Răspunsul 14 → D-008: fără reclame, grafice complicate, termeni prea tehnici și
  colectare excesivă de date personale.

Ce a rămas neclar după interviu:

- Răspunsul 9 → Q-007 (pragul de alertă implicit) și Q-010 (evenimentele grave).
- Răspunsul 10 → Q-008 (canalele de alertă).
- Răspunsul 13 → Q-009 (după câte ore un senzor e considerat oprit).

Răspunsurile 1, 4 și 5 nu au dus încă la o decizie.
