# Open questions — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> Unknowns. Work that depends on an open question is out of scope until it is
> answered. Only the user answers; an agent never answers by guessing. An agent may
> write a `Proposed answer` the evidence supports; the question stays
> `investigating` until the user confirms it.
> Answered entries stay, with the answer and date, and usually become a D- or PATTERN-.
<!-- graffino-agentic:end -->

## Index
- Q-001 · What does the app do, for whom, and where does it run?
- Q-002 · Which stack and which install, build, run and lint commands? · _answered_
- Q-003 · Which test runner, and what is the test command? · _answered_
- Q-004 · How is the app released and deployed (branches, versioning, host)?
- Q-005 · How do we screenshot this app?
- Q-006 · What are the design tokens, and is there a design board or Figma file?
- Q-007 · Care e pragul de alertă implicit?
- Q-008 · Prin ce canale trimite aplicația alerte?
- Q-009 · După câte ore fără date e considerat oprit un senzor?
- Q-010 · Intră evenimentele grave (explozie, eveniment nuclear) în aplicație și din ce sursă?
- Q-011 · Cum se calculează scorul și la ce valori se schimbă culoarea cercului? · _answered_
- Q-012 · Ce versiuni și biblioteci folosește serverul Java? · _answered_

---

## Q-001 · What does the app do, for whom, and where does it run?
- **Status:** open
- **Blocks:** AGENTS.md section 1, ARCHITECTURE.md, CONTEXT.md terms, every feature plan.
- **Who answers:** the project owner

## Q-002 · Which stack and which install, build, run and lint commands?
- **Status:** answered
- **Blocks:** AGENTS.md section 2, the definition of done, the first code plan.
- **Who answers:** the project owner
- **Answer:** 2026-12-22 · tehnologiile sunt în D-013 (la început D-009), comenzile în AGENTS.md, secțiunea 2.

## Q-003 · Which test runner, and what is the test command?
- **Status:** answered
- **Blocks:** tests-first in /build; the definition of done.
- **Who answers:** the project owner
- **Answer:** 2026-12-22 · Vitest pentru worker (D-013); comanda e în AGENTS.md, secțiunea 2.

## Q-004 · How is the app released and deployed (branches, versioning, host)?
- **Status:** open
- **Blocks:** AGENTS.md section 5.
- **Context:** Găzduirea e hotărâtă în D-015, iar publicarea se face din `main` (docs/DEPLOY.md). Rămâne de hotărât dacă versiunile se numerotează.
- **Who answers:** the project owner

## Q-005 · How do we screenshot this app?
- **Status:** open
- **Blocks:** the UI step of /build; DESIGN.md procedure step 5.
- **Who answers:** the project owner (once the stack is chosen; e.g. a headless browser script)

## Q-006 · What are the design tokens, and is there a design board or Figma file?
- **Status:** open
- **Blocks:** DESIGN.md token tables and Source; every new screen mock.
- **Who answers:** the project owner or designer

## Q-007 · Care e pragul de alertă implicit?
- **Status:** open
- **Blocks:** valoarea de pornire a alertelor (D-005).
- **Who answers:** the project owner
- **Context:** INTERVIEW.md, răspunsul 9: vor un prag stabilit în aplicație, dar nu au dat o valoare.

## Q-008 · Prin ce canale trimite aplicația alerte?
- **Status:** open
- **Blocks:** trimiterea alertelor și ecranul de setări (D-005).
- **Who answers:** the project owner
- **Context:** INTERVIEW.md, răspunsul 10: vor să le poată seta, dar nu au numit un canal sau ore.

## Q-009 · După câte ore fără date e considerat oprit un senzor?
- **Status:** open
- **Blocks:** trecerea la cel mai apropiat senzor (D-006).
- **Who answers:** the project owner
- **Context:** INTERVIEW.md, răspunsul 13: descrie ce face aplicația, nu și după cât timp.

## Q-010 · Intră evenimentele grave (explozie, eveniment nuclear) în aplicație și din ce sursă?
- **Status:** open
- **Blocks:** alertele pentru evenimente grave.
- **Who answers:** the project owner
- **Context:** INTERVIEW.md, răspunsul 9 le cere; sursele din D-011 nu conțin această informație.

## Q-011 · Cum se calculează scorul și la ce valori se schimbă culoarea cercului?
- **Status:** answered
- **Blocks:** cercul de pe ecranul principal (D-003).
- **Who answers:** the project owner
- **Context:** INTERVIEW.md, răspunsul 7: cere un scor și culorile verde, galben, roșu, dar nu spune ce poluant sau ce valori.
- **Answer:** 2026-12-21 · pragurile indicelui european, grupate în 3 culori: D-010.

## Q-012 · Ce versiuni și biblioteci folosește serverul Java?
- **Status:** answered
- **Blocks:** construirea serverului web în Java.
- **Who answers:** the project owner
- **Context:** D-013 stabilește Java cu Spring Boot. De ales la planul serverului: versiunile, unealta de build, cum se fac paginile, login-ul și testele.
- **Answer:** 2026-12-22 · Java 25, Spring Boot 4.2.1, Maven cu wrapper, SQL direct prin `JdbcClient`, pagini cu Thymeleaf și JavaScript, login cu Spring Security (sesiuni, bcrypt), teste cu JUnit pe Postgres real (D-013). Înlocuit pe 2026-12-28 cu Java simplu, fără Spring: D-017.
