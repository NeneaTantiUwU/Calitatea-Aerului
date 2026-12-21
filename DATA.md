## Sursa 1: EEA (date ANPM raportate la Agenția Europeană de Mediu, Cluj-Napoca)

EEA este sursa oficială la care ANPM raportează datele stațiilor, nu cere cheie API și dă valori în µg/m³, cu istoric orar.

- Serviciu: EEA Air Quality Download Service
  - lista fișierelor: `POST https://eeadmz1-downloads-api-appservice.azurewebsites.net/ParquetFile/urls`
    cu `countries: ["RO"]`, `cities: ["Cluj-Napoca"]`, `pollutants: ["PM2.5", "PM10"]`,
    `dataset: 1`, `aggregationType: "hour"`
  - fișierele: Parquet, câte unul pe stație și poluant, în
    `https://eeadmz1batchservice02.blob.core.windows.net/airquality-p/RO/`
- Coloane: Samplingpoint, Pollutant, Start, End, Value, Unit, AggType, Validity,
  Verification, ResultTime, DataCapture, FkObservationLog
- Unitate: ug.m-3 (µg/m³), valori orare; `Validity = 1` valid, `-1` invalid
- Data verificării: 2026-12-20 (stații, date); 2026-12-21 (prospețime, restricții)

Stațiile din Cluj-Napoca (valori orare 2026-01-01 → 2026-11-23):

| Stația (cod EEA) | PM10 | PM2.5 | Ore valide (PM10) | Ore invalide |
| ---------------- | ---- | ----- | ----------------- | ------------ |
| RO0073A          | da   | nu    | 7385              | 448          |
| RO0074A          | da   | da    | 7703              | 130          |
| RO0075A          | da   | da    | 7715              | 118          |
| RO0076A          | da   | nu    | 7249              | 584          |

- Stația propusă pentru comparație: **RO0075A**. Măsoară PM2.5 și PM10 și are cele
  mai multe ore valide (7715). Rezervă: RO0074A. De aflat ce stație ANPM (CJ-…) este
  RO0075A și unde e: lista de stații EEA (PanEuropean_metadata.csv) a răspuns cu
  HTTP 403 la 2026-12-20, iar pagina de metadate EEA tot cu 403 la 2026-12-21, la
  cereri automate. De căutat manual, în browser, codul RO0075A pe
  https://discomap.eea.europa.eu/App/AQViewer/index.html?fqn=Airquality_Dissem.b2g.measurements
- Folosire: referință pe **istoric** (2026-01-01 → 2026-11-23), pentru comparația și
  corecția senzorilor. Dacă fluxul EEA repornește, aplicația preia și datele noi.
- **Prospețime:** la 2026-12-20 și din nou la 2026-12-21, ultima valoare validă este din 2026-11-23 08:00
  (ResultTime 2026-11-23 09:02:29), la toate stațiile. Datele EEA „la zi” pentru
  Cluj nu s-au mai actualizat de atunci.
- Link termeni/licenta: https://www.eea.europa.eu/en/legal-notice
- Licenta/conditii: CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/), cu atribuirea sursei
- Atribuire in aplicatie: "Date: ANPM, prin Agenția Europeană de Mediu (EEA)"
- Restrictii (din ghidul oficial EEA „How to use Air Quality Downloads”, mai 2026,
  https://eeadmz1-downloads-webapp.azurewebsites.net/content/documentation/How_To_Downloads.pdf):
  1. **Mărimea unei descărcări.** O singură cerere poate aduce cel mult 600 MB de date.
     Dacă cererea e mai mare, EEA trimite doar o parte și răspunde cu codul 206
     („conținut parțial”) în loc de 200 („totul e în regulă”). Datele din Cluj au
     câțiva MB, deci limita nu ne afectează. EEA nu publică o limită de cereri pe
     minut sau pe zi.
  2. **Cum se cer datele dintr-un program.** EEA poate da datele ca arhivă sau ca listă
     de link-uri, câte unul pentru fiecare fișier. Pentru programe recomandă lista de
     link-uri (cererea `ParquetFile/urls`), pe care o numește „cea mai stabilă”.
  3. **Identificarea.** La fiecare cerere se pot trimite, opțional, o adresă de email
     (ca EEA să ne poată contacta dacă programul face probleme) și de unde vine cererea
     (de exemplu „API” sau „Custom script”). Nu sunt obligatorii, doar recomandate.
  4. **Date neverificate.** Folosim datele „la zi” (setul E2a), trimise de ANPM pe măsură
     ce stațiile măsoară. Nu sunt încă verificate oficial, deci pot conține erori.
     Varianta verificată (setul E1a) apare abia în anul următor, iar unele valori se pot
     schimba atunci.
  5. **Ora.** EEA dă orele în ora universală plus o oră (UTC+1). Senzorii
     Sensor.Community dau orele în ora universală (UTC; verificat, vezi Sursa 2,
     punctul 8). Aceeași „ora 10:00” înseamnă deci momente diferite în cele două
     surse, la o oră distanță. Orele trebuie aduse la aceeași referință înainte de
     comparație, altfel comparăm ore decalate.
  6. **Proprietarul datelor.** EEA nu măsoară nimic: doar publică datele primite de la
     ANPM. Conform politicii EEA, datele primite de la alții pot avea condiții proprii
     (https://www.eea.europa.eu/legal/eea-data-policy). De aceea atribuirea numește
     ANPM ca sursă, nu doar EEA.

## Sursa 2: Sensor.Community (Cluj-Napoca, senzorii 93201, 69696, 92577, 93198)

| Senzor | Tip    | Coordonate       | Distanța de centru |
| ------ | ------ | ---------------- | ------------------ |
| 93201  | SPS30  | 46.7671, 23.5964 | 0,4 km             |
| 69696  | SDS011 | 46.7732, 23.5897 | 0,9 km             |
| 92577  | SDS011 | 46.7722, 23.5859 | 1,1 km             |
| 93198  | SPS30  | 46.7540, 23.5940 | 1,8 km             |

Toți patru sunt montați afară (`indoor=0`) și au date în arhivă în toate cele 10 zile
verificate între 2026-10-25 și 2026-12-18.

Suprapunerea cu stația EEA: toți patru au fișier în arhivă în fiecare din cele 32 de
zile verificate (5, 15 și 25 ale fiecărei luni, 2026-01-05 → 2026-11-15), deci acoperă
toată perioada cu date EEA (ianuarie–noiembrie 2026).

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
     când serviciul revine.
  8. **Ora.** Orele sunt în ora universală (UTC), atât în API, cât și în arhivă.
     Verificat pe 2026-12-21, la 12:56 UTC: ultimele măsurători ale senzorilor 93201,
     69696, 92577 și 93198 erau cu 0,2–3 minute în urma orei UTC (în ora României
     diferența ar fi fost de aproximativ 2 ore). Arhiva folosește același ceas: fișierul
     din 2026-12-20 al senzorului 90706 conține exact orele date de API în acea zi
     (18:03:52 și 18:06:20). Arhiva scrie ora fără marcajul „Z”, deci la import o
     tratăm explicit ca UTC.
