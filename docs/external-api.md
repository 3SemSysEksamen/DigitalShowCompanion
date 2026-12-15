# Eksternt import-API (issue #170)

Import-API'et lader et eksternt system (fx DKK's tilmeldingssystem eller en dommer-app)
sende **tilmeldinger** og **resultater** ind i Digital Show Companion. Alle endpoints ligger
under `/api/v1/` og er **idempotente**: Den samme fil kan sendes flere gange uden at give
dubletter.

| Metode | Sti | Hvad | Svar |
|---|---|---|---|
| `PUT` | `/api/v1/entries` | Importér en batch af tilmeldinger (upsert) | 200 + opsummering, 400 ved ugyldig body, 401 uden gyldig nøgle |
| `GET` | `/api/v1/entries?showDayId={id}` | Dagens tilmeldinger | 200, 400 uden `showDayId`, 404 ukendt dag, 401 |
| `PUT` | `/api/v1/results` | Importér en batch af bedømmelser (upsert) | 200 + opsummering, 400, 401 |
| `GET` | `/api/v1/results?showDayId={id}` | Dagens bedømmelser | 200, 400, 404, 401 |
| `DELETE` | `/api/v1/results/{dogShowingId}` | Nulstil én fremvisning: slet bedømmelsen og/eller "ikke mødt" | 204, 404 (ukendt fremvisning eller intet at nulstille), 401 |

## Adgang: X-API-Key

Alle kald skal have headeren `X-API-Key` med den aftalte nøgle. Login med JWT
(`/api/auth/login`) giver **ikke** adgang til `/api/v1`, heller ikke for admin.

- Nøglen sættes på serveren med miljøvariablen `EXTERNAL_API_KEY` (property `external.api-key`).
  I produktion sendes den videre til containeren af `compose.prod.app.yml`.
- Er variablen ikke sat, afvises alle `/api/v1`-kald med **401**. Resten af appen virker som før.
- Manglende eller forkert nøgle giver **401**.

Lokalt (eksemplerne nedenfor):

```bash
export EXTERNAL_API_KEY=min-lokale-test-noegle   # før backend startes
export BASE=http://localhost:8080                 # eller hvor backend kører
export KEY="X-API-Key: $EXTERNAL_API_KEY"
```

## Svarformat for import

Begge `PUT`-endpoints svarer med en opsummering. Hver række tælles præcis én gang:

```json
{
  "created": 2,
  "updated": 0,
  "unchanged": 1,
  "errors": [
    { "index": 3, "message": "Hunden er 3 måneder på udstillingsdagen og kan ikke stille i VETERAN." }
  ]
}
```

- `index` er rækkens plads i listen (0-baseret).
- **Én dårlig række vælter ikke batchen.** Hver række gemmes i sin egen transaktion; de gode
  rækker gemmes, de dårlige står i `errors`.
- Kun en ugyldig body som helhed (fx manglende `entries`-liste eller ødelagt JSON) giver
  **400** (ProblemDetail).

## Tilmeldinger: `PUT /api/v1/entries`

Eksempelfil: [`external-api/entries-example.json`](external-api/entries-example.json)

```json
{
  "entries": [
    { "dogId": 918, "showDayId": 7, "dogClass": "AABEN" },
    { "registrationNumber": "DK02639/2026", "showDayId": 7, "dogClass": "JUNIOR" },
    { "dogId": 978, "showDayId": 7, "dogClass": "MELLEM" }
  ]
}
```

| Felt | Krav | Beskrivelse |
|---|---|---|
| `dogId` | `dogId` eller `registrationNumber` | Hundens id |
| `registrationNumber` | `dogId` eller `registrationNumber` | Registreringsnummer (aktuelt eller tidligere). Angives begge, skal de passe sammen. |
| `showDayId` | påkrævet | Udstillingsdagen |
| `dogClass` | påkrævet | `BABY`, `HVALP`, `JUNIOR`, `MELLEM`, `AABEN`, `BRUGS`, `CHAMPION`, `VETERAN` |

Regler:

- En hund kan kun være tilmeldt én gang pr. dag (unique-constraint på `Entry`). Findes
  tilmeldingen, er rækken `unchanged` (samme klasse) eller `updated` (ny klasse).
- Klassen kan ikke ændres, når hunden allerede er placeret i kataloget (har en fremvisning).
- Hundens alder på dagen skal passe til klassen (`DogClass.acceptsAge`).
- Nye tilmeldinger får ikke katalognummer eller ring. Det sker i katalogprocessen, ikke i importen.

```bash
curl -s -X PUT "$BASE/api/v1/entries" \
  -H "$KEY" -H "Content-Type: application/json" \
  --data-binary @docs/external-api/entries-example.json
# {"created":2,"updated":0,"unchanged":1,"errors":[]}

# Samme fil igen: ingen dubletter
curl -s -X PUT "$BASE/api/v1/entries" \
  -H "$KEY" -H "Content-Type: application/json" \
  --data-binary @docs/external-api/entries-example.json
# {"created":0,"updated":0,"unchanged":3,"errors":[]}

# Se dagens tilmeldinger
curl -s "$BASE/api/v1/entries?showDayId=7" -H "$KEY"
```

## Resultater: `PUT /api/v1/results`

Eksempelfil: [`external-api/results-example.json`](external-api/results-example.json)

```json
{
  "results": [
    {
      "entryId": 1017,
      "grade": "EXCELLENT",
      "judgedAt": "2026-12-05T10:11:00+01:00",
      "hasCk": true,
      "classPlacement": 1,
      "critique": "Velbygget junior med gode bevægelser fra siden.",
      "awards": ["JUNIOR_CERT"]
    }
  ]
}
```

| Felt | Krav | Beskrivelse |
|---|---|---|
| `dogShowingId` | `dogShowingId` eller `entryId` | Fremvisningen (hunden i en bedømmelsesblok) |
| `entryId` | `dogShowingId` eller `entryId` | Tilmeldingen. Virker, når tilmeldingen har præcis én fremvisning (det normale). |
| `grade` | påkrævet (undtagen ved `absent`) | `SAERDELES_LOVENDE`, `LOVENDE`, `MINDRE_LOVENDE` (hvalpe) eller `EXCELLENT`, `VERY_GOOD`, `GOOD`, `SUFFICIENT`, `CANNOT_BE_JUDGED`, `DISQUALIFIED` |
| `judgedAt` | påkrævet (undtagen ved `absent`) | ISO-8601 **med offset eller Z**, fx `2026-12-05T10:17:00+01:00` eller `2026-12-05T09:17:00Z` |
| `hasCk` | valgfri | `true`/`false` (standard `false`) |
| `classPlacement` | valgfri | Placering i klassen, 1..n |
| `sexPlacement` | valgfri | Placering i bedste hanhund/tæve (BIK), 1-4 |
| `critique` | valgfri | Dommerens kritik |
| `awards` | valgfri | Fx `["CAC", "BIR"]`. Se `AwardType` for alle værdier. |
| `absent` | valgfri | `true` = hunden er ikke mødt. De øvrige felter ignoreres. |

Regler:

- **Upsert pr. fremvisning.** Rækken erstatter hele bedømmelsen: felter, der udelades, bliver
  tomme. Samme række sendt igen giver `unchanged`.
- **Dommeren** sættes automatisk til blokkens dommer (`StaffAssignment` med rolle `dommer`,
  lavest id), ligesom i seed og `backend/sql/demo-5-december.sql`. En blok uden dommer afvises.
- Bedømmelsen valideres mod projektets regler (`JudgingRules`): karakter skal passe til
  klassens skala, CK kræver Excellent, BIK kræver CK, præmier skal være lovlige osv.
  Overtrædelser står i `errors`.
- **Ikke mødt:** `{"entryId": 706, "absent": true}` markerer hunden som "IKKE MØDT", når
  ringsekretæren krydser den af. Hunden bliver stående i kataloget. En hund, der er meldt ikke
  mødt, kan ikke bedømmes, og en bedømt hund kan ikke meldes ikke mødt. Nulstil med `DELETE`.

```bash
curl -s -X PUT "$BASE/api/v1/results" \
  -H "$KEY" -H "Content-Type: application/json" \
  --data-binary @docs/external-api/results-example.json
# {"created":4,"updated":0,"unchanged":0,"errors":[]}

# Se dagens bedømmelser (her står også dogShowingId)
curl -s "$BASE/api/v1/results?showDayId=7" -H "$KEY"

# Slet én bedømmelse igen
curl -s -i -X DELETE "$BASE/api/v1/results/626" -H "$KEY"
# HTTP/1.1 204
```

Eksempel på en række, der afvises, mens resten af batchen gemmes:

```bash
curl -s -X PUT "$BASE/api/v1/results" -H "$KEY" -H "Content-Type: application/json" -d '{
  "results": [
    { "entryId": 880, "grade": "GOOD", "judgedAt": "2026-12-05T10:15:00+01:00", "hasCk": true },
    { "entryId": 706, "grade": "SAERDELES_LOVENDE", "judgedAt": "2026-12-05T10:02:00+01:00" }
  ]}'
# {"created":1,"updated":0,"unchanged":0,"errors":[{"index":0,"message":"Bedømmelsen strider mod reglerne: CK kræver EXCELLENT, hunden har GOOD."}]}
```

## Demo: resultater skubber tidsplanen

Ring 26 (Ring 1, Australsk Kelpie m.fl.) på dag 7 (5. december 2026) starter kl. 10:00, og
hundene er planlagt med 3 minutters mellemrum. Eksempelfilen bedømmer de fire første hunde
lidt for sent (sidste hund planlagt 10:09, bedømt 10:15).

```bash
# 1) Før: ringen følger planen
curl -s "$BASE/api/delays/26/ring"
# "PT0S"

# 2) Send resultaterne
curl -s -X PUT "$BASE/api/v1/results" \
  -H "$KEY" -H "Content-Type: application/json" \
  --data-binary @docs/external-api/results-example.json

# 3) Efter: ringen er 6 minutter bagud, og de resterende hundes tider er skubbet
curl -s "$BASE/api/delays/26/ring"
# "PT6M"
curl -s "$BASE/api/delays/26/entries"

# 4) Nulstil demoen: slet de fire bedømmelser igen
for id in $(curl -s "$BASE/api/v1/results?showDayId=7" -H "$KEY" | jq '.[].dogShowingId'); do
  curl -s -o /dev/null -X DELETE "$BASE/api/v1/results/$id" -H "$KEY"
done
curl -s "$BASE/api/delays/26/ring"
# "PT0S"
```

Resultaterne kan også ses i appen på ringsiden for dag 7, Ring 1.

## Om id'erne i eksempelfilerne

Id'erne passer til en database seedet med standardindstillingerne fra `dev`- og
`docker`-profilen (`seed.random-seed=42`, `seed.max-dogs-per-show=500`,
`seed.history-from=2026-11-01`, `seed.today=2026-12-05`). Med andre seed-indstillinger
får hunde og tilmeldinger andre id'er; brug så `GET /api/v1/entries?showDayId=7` til at finde
gyldige id'er.
