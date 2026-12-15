# DigitalShowCompanion
 
> https://www.digitalshowcompanion.dk/
> - brugernavn: `adimin@dkk.test`
> - password: `dkk1234`
 
Vi har udviklet en webapplikation til Dansk Kennel Klub (DKK), som gør det nemmere for udstillere og publikum at følge med i en hundeudstilling. Med applikationen kan man se udstillinger, ringe, racer og hunde, følge bestemte hunde og ringe og få et estimat på, hvornår en hund bliver bedømt. Projektet er udarbejdet som eksamensprojekt på 3. semester af Datamatiker uddannelsen, med DKK som kunde.
 
Systemet består af ét mono-repository med to dele:
- **Backend:** [`backend/`](backend) (Spring Boot REST API)
- **Frontend:** [`frontend/`](frontend) (React med Vite)
 
## Indhold
- [Features](#features)
- [Teknologier](#teknologier)
- [Værktøjer](#værktøjer)
- [Modeller og diagrammer](#modeller-og-diagrammer)
- [Installation](#installation)
- [Testdata](#testdata)
- [Test](#test)
- [CI/CD](#cicd)
- [Developers](#developers)
 
---
## Features
- Oversigt over kommende og afsluttede udstillinger
- Detaljer for en udstilling: udstillingsdage, praktisk info og katalog
- Ringliste og ringdetaljer med racer, køn og klasser
- Racer fordelt på FCI-grupper
- Hundedetaljer med bedømmelse, karakter og placering
- Login med JWT
- Følg hunde og ringe (kræver login)
- Estimeret tidspunkt for bedømmelse ud fra tidsplanen i ringen

 
## Teknologier
- ![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white) _Ver. 25_
- ![spring boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white) _Ver. 4.2.0_ (Spring Web MVC, Spring Data JPA og Spring Security)
- ![JWT](https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=JSON%20web%20tokens) _jjwt ver. 0.12.6_
- ![mysql](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white) _Ver. 8.4_
- ![Maven](https://img.shields.io/badge/apachemaven-C71A36.svg?style=for-the-badge&logo=apachemaven&logoColor=white) _Ver. 3.9.12_
- ![React](https://img.shields.io/badge/react-%2320232a.svg?style=for-the-badge&logo=react&logoColor=%2361DAFB) _Ver. 19_
- ![Vite](https://img.shields.io/badge/vite-%23646CFF.svg?style=for-the-badge&logo=vite&logoColor=white) _Ver. 8_
- ![Node.js](https://img.shields.io/badge/node.js-6DA55F?style=for-the-badge&logo=node.js&logoColor=white) _Ver. 22_
- ![Docker](https://img.shields.io/badge/docker-%230db7ed.svg?style=for-the-badge&logo=docker&logoColor=white)
- ![Nginx](https://img.shields.io/badge/nginx-%23009639.svg?style=for-the-badge&logo=nginx&logoColor=white)
- ![GitHub Actions](https://img.shields.io/badge/github%20actions-%232671E5.svg?style=for-the-badge&logo=githubactions&logoColor=white)
- ![Azure](https://img.shields.io/badge/azure-%230072C6.svg?style=for-the-badge&logo=microsoftazure&logoColor=white) _VM til drift_
- _H2 in-memory database til tests_
- _JUnit til tests af backenden_
 
## Værktøjer
- ![intellij](https://img.shields.io/badge/IntelliJ_IDEA-000000.svg?style=for-the-badge&logo=intellij-idea&logoColor=white)
- ![GitHub](https://img.shields.io/badge/github-%23121011.svg?style=for-the-badge&logo=github&logoColor=white)
- ![Claude](https://img.shields.io/badge/Claude-D97757?style=for-the-badge&logo=claude&logoColor=white)
 
AI er primært brugt til at generere vores testdata (InitData) og som hjælp til fejlhåndtering.
 
## Modeller og diagrammer
 
 
### ER-diagram

ER-diagrammet viser databasens tabeller og relationer. En udstilling (`dog_show`) består af en eller flere udstillingsdage (`show_day`), og hver dag har ringe (`ring`). En hund (`dog`) tilhører en race (`breed`), som hører til en FCI-gruppe (`fci_group`). En tilmelding (`entry`) kobler en hund til en udstilling i en bestemt klasse. I ringen er tilmeldingerne samlet i bedømmelsesblokke (`judging_block`), som er race + køn + klasse, og resultatet af bedømmelsen gemmes som `judging` og `award`. Brugere (`app_user`) kan følge hunde og ringe.

![ER-diagram](docs/er-diagram.png)

## Projektstruktur
```
DigitalShowCompanion/
├── backend/                  Spring Boot REST API
│   └── src/main/
│       ├── java/org/example/backend/
│       │   ├── auth/         JWT: generering og validering af tokens
│       │   ├── config/       Security og CORS
│       │   ├── controller/   REST endpoints (/api/...)
│       │   ├── service/      Forretningslogik
│       │   ├── repository/   JPA repositories
│       │   ├── model/        Entiteter, enums og DTO'er med mappers
│       │   ├── judging/      Regler for gyldige bedømmelser
│       │   ├── utils/        Beregning af estimeret tidsplan
│       │   └── seed/         Opretter testdata ved opstart
│       └── resources/
│           ├── application*.properties   Profiler: dev, docker, ci
│           └── seed/         CSV-filer med testdata
├── frontend/                 React-app
│   └── src/
│       ├── api/              Kald til backend
│       ├── pages/            Sider (én pr. route)
│       ├── features/         Større dele af sider
│       ├── components/       Genbrugelige komponenter
│       ├── context/          React context
│       └── utils/            Hjælpefunktioner
├── .github/workflows/        CI/CD pipelines
├── compose.test.yml          Hele stakken lokalt (db + backend + frontend)
├── compose.prod.db.yml       Database i produktion
├── compose.prod.app.yml      Backend og frontend i produktion
└── .env.example              Eksempel på miljøvariabler
```

## Installation

### Krav
- Java 25 og Maven (eller den medfølgende `mvnw`)
- Node.js 22
- MySQL 8, eller Docker
 
 
### Miljøvariabler
Backenden signerer login-tokens med en hemmelig nøgle, som skal sættes som miljøvariablen `JWT_KEY`. Nøglen skal være mindst 32 tegn lang.

Til `dev`-profilen skal databasen også sættes op:

| Variabel | Eksempel |
|---|---|
| `DEV_DATABASE_URL` | `jdbc:mysql://localhost:3306/digitalShowCompanionDB` |
| `DEV_USERNAME` | `root` |
| `DEV_PASSWORD` | `din-adgangskode` |
| `JWT_KEY` | en tilfældig streng på mindst 32 tegn |

I IntelliJ sættes de under *Run Configuration > Environment variables*.

### Med Docker (anbefalet)
Starter database, backend og frontend på én gang:

```
git clone https://github.com/3semSysEksamen/DigitalShowCompanion
cd DigitalShowCompanion
cp .env.example .env
# tilføj JWT_KEY=<mindst 32 tegn> i .env
docker compose --env-file .env -f compose.test.yml up --build
```

| Tjeneste | Adresse |
|---|---|
| Frontend | http://localhost |
| Backend API | http://localhost:8080/api |
| Health check | http://localhost:8081/actuator/health |

### Backend lokalt
```
cd backend
./mvnw spring-boot:run
```

### Frontend lokalt
```
cd frontend
npm install
npm run dev
```

Frontend kører på http://localhost:5173. Vite sender alle kald til `/api` videre til backenden på port 8080.

## Testdata
Når databasen er tom, fylder `DataSeeder` den med udstillinger, hunde, dommere og resultater baseret på rigtige data fra DKK. Hvad der findes, afhænger af `seed.today`. Se [seed/README.md](backend/src/main/resources/seed/README.md) for detaljer.
Testbrugere (password: `dkk1234`):

| Email | Rolle |
|---|---|
| `admin@dkk.test` | Admin |
| `ejer@dkk.test` | Hundeejer med 3 hunde |
| `foelger@dkk.test` | Bruger, der følger 4 hunde |

## Test
Backend (`ci`-profilen bruger en H2-database i hukommelsen, så der ikke skal køre en MySQL):
```
cd backend
./mvnw verify -Dspring.profiles.active=ci
```

Frontend:
```
cd frontend
npm run lint
npm run build
```

## CI/CD
| Workflow | Hvornår | Hvad |
|---|---|---|
| `ci.yml` | Push og pull request til `main`, `staging`, `dev` | Kører Maven-tests, lint og build af frontend og en Docker-test af hele stakken |
| `ci-cd.yml` | Når der udgives en release | Bygger Docker images, sender dem til GitHub Container Registry og deployer til Azure VM via SSH |

## Developers

- Julie Jensine Juul Sundsdal - [jsdsdal](https://github.com/jsdsdal)
- Namira Mubin Rehman - [Namirah0310](https://github.com/Namirah0310)
- Isobel Schultz - [Bishobos](https://github.com/Bishobos)
- Erik Lindkvist Thomsen - [lindkvst](https://github.com/lindkvst)
- Anne-Sophie Phanseeda - [anph1000](https://github.com/anph1000)
- Johan Oliver Larsen - [johanlarsen](https://github.com/johanlarsen)



<br>
**Udarbejdet som eksamensprojekt på Datamatiker 3. semester på EK (Erhvervsakademi København) i efteråret 2026.**
