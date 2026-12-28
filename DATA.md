## Sursa 1: Open-Meteo Air Quality (Cluj-Napoca)

Open-Meteo dă valori orare pentru PM2.5, PM10, NO₂ și O₃, fără cheie API. **Nu sunt
măsurători**, ci estimări dintr-un model european de prognoză (CAMS). Aplicația trebuie să
spună asta lângă fiecare valoare.

- API: `https://air-quality-api.open-meteo.com/v1/air-quality`, cu `latitude=46.77`,
  `longitude=23.59`, `hourly=pm10,pm2_5`, `timezone=GMT`
- Rezoluție: aproximativ 11 km, deci practic o singură valoare pentru tot orașul
- Unitate: µg/m³; ora: UTC
- Istoric: `past_days`, cel mult 92 de zile
- Data verificării: 2026-12-22 (la 10:00 UTC avea valoarea orei curente: PM2.5 19,6;
  PM10 23,7)
- Documentație: https://open-meteo.com/en/docs/air-quality-api
- Link termeni/licenta: https://open-meteo.com/en/terms și https://open-meteo.com/en/licence
- Licenta/conditii: CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/), cu
  atribuirea sursei
- Atribuire in aplicatie: "Date: Open-Meteo.com, din prognoza CAMS European air quality
  forecasts, ENSEMBLE data (Copernicus)", cu link spre https://open-meteo.com/, lângă
  locul unde apar datele
- Restrictii:
  1. **Doar necomercial.** Varianta gratuită nu e permisă în aplicații cu reclame sau
     abonamente. Aplicația nu are reclame (D-008).
  2. **Număr de cereri.** Sub 10.000 pe zi, 5.000 pe oră și 600 pe minut. O cerere pe
     oră e mult sub limită.
  3. **Actualizare.** Modelul se recalculează o dată sau de două ori pe zi (documentația
     spune ambele), deci nu are rost să cerem des.
  4. **Valoarea e pentru ora exactă**, nu media orei. Contează la comparația cu senzorii.
  5. **Fără garanții.** Serviciul poate avea erori sau întreruperi. Documentația nu spune
     dacă valorile trecute se pot schimba.

## Sursa 2: Sensor.Community (Cluj-Napoca, senzorii 93201, 69696, 92577, 93198)

| Senzor | Tip    | Coordonate       | Distanța de centru |
| ------ | ------ | ---------------- | ------------------ |
| 93201  | SPS30  | 46.7671, 23.5964 | 0,4 km             |
| 69696  | SDS011 | 46.7732, 23.5897 | 0,9 km             |
| 92577  | SDS011 | 46.7722, 23.5859 | 1,1 km             |
| 93198  | SPS30  | 46.7540, 23.5940 | 1,8 km             |

Toți patru sunt montați afară (`indoor=0`) și au date în arhivă în toate cele 10 zile
verificate între 2026-10-25 și 2026-12-18.

Istoric: toți patru au fișier în arhivă în fiecare din cele 32 de zile verificate (5, 15 și
25 ale fiecărei luni, 2026-01-05 → 2026-11-15).

- API date curente: https://data.sensor.community/airrohr/v1/sensor/{id}/
- Arhivă zilnică (CSV): https://archive.sensor.community/YYYY-MM-DD/
- Data verificării: 2026-12-20 (senzori, arhivă); 2026-12-21 (documentația API, ora,
  întreruperea de la punctul 7)
- Link termeni/licenta: https://sensor.community/en/privacy-terms/
- Licenta/conditii: subsolul sensor.community trimite, la „DB Contents License”, la
  Open Data Commons DbCL v1.0 (https://opendatacommons.org/licenses/dbcl/1-0/).
  DbCL permite folosirea liberă a datelor și nu cere atribuire.
- Atribuire in aplicatie: "Date: Sensor.Community (senzori voluntari), licență DbCL v1.0".
  Licența nu o cere, dar o afișăm ca să fie clar că aceste date nu sunt măsurate de noi
  și nu sunt oficiale.
- Restrictii (din documentația oficială a API-ului,
  https://github.com/opendata-stuttgart/meta/wiki/EN-APIs):
  1. **Fără cont sau cheie.** Datele se cer simplu, fără parolă sau cheie API.
  2. **Identificarea e obligatorie.** Din noiembrie 2022, fiecare cerere trebuie să
     trimită un „User-Agent”: un text care spune ce program face cererea. Ideal
     conține și un contact, ca administratorii să ne poată scrie dacă cerem prea des.
  3. **Adresa corectă.** Datele se cer de la `data.sensor.community`. Adresa
     `api.sensor.community` e doar pentru senzorii care trimit date, nu pentru citit.
  4. **Cât de des.** Fiecare cerere întoarce măsurătorile din ultimele 5 minute, iar
     datele se actualizează cel mult o dată pe minut. Nu are rost să cerem mai des de
     câteva minute. Documentația nu publică o limită exactă de cereri.
  5. **Arhiva.** Fișierele zilnice (CSV) apar o dată pe zi, în jurul orei 8 dimineața,
     doar pentru senzorii publici. Datele de azi sunt în arhivă abia mâine.
  6. **Un senzor pe cerere.** Cerem fiecare senzor după ID
     (`/airrohr/v1/sensor/{id}/`), nu toți senzorii dintr-o zonă (`area=`): cererea
     e mai mică, iar rezultatul conține doar senzorii aleși.
  7. **Fără garanții.** Senzorii sunt ai unor voluntari: se pot opri, muta sau
     dispărea oricând, iar serviciul poate avea întreruperi. Exemplu observat pe
     2026-12-21, între 10:38 și 11:09 UTC (verificat la fiecare 2 minute, din Windows
     și din Ubuntu, pe aceeași conexiune): API-ul a răspuns, dar fără nicio
     măsurătoare, nici pentru Cluj, nici la nivel global, iar arhiva nu a răspuns
     deloc. Serviciul funcționa din nou la 12:56 UTC. Aplicația trebuie deci să meargă
     și fără date noi: păstrează ultimele valori, arată de când sunt și reia importul
     când serviciul revine. S-a repetat pe 2026-12-24, între 07:14 și 10:39 UTC, și pe
     2026-12-25, între 02:02 și 10:15 UTC: API-ul a dat liste goale pentru toți cei 4 senzori,
     iar orele lipsesc și din arhivă, deci golurile nu se pot recupera.
  8. **Ora.** Orele sunt în ora universală (UTC), atât în API, cât și în arhivă.
     Verificat pe 2026-12-21, la 12:56 UTC: ultimele măsurători ale senzorilor 93201,
     69696, 92577 și 93198 erau cu 0,2–3 minute în urma orei UTC (în ora României
     diferența ar fi fost de aproximativ 2 ore). Arhiva folosește același ceas: fișierul
     din 2026-12-20 al senzorului 90706 conține exact orele date de API în acea zi
     (18:03:52 și 18:06:20). Arhiva scrie ora fără marcajul „Z”, deci la import o
     tratăm explicit ca UTC.

## Surse verificate și nefolosite

- **EEA (stațiile oficiale ANPM din Cluj-Napoca):** datele „la zi” se opresc la 2026-11-23
  08:00 pentru toate cele 4 stații (RO0073A–RO0076A), verificat la 2026-12-20, 12-21 și
  12-22. Nu poate fi colectată continuu, deci a fost înlocuită cu Open-Meteo (D-011).
