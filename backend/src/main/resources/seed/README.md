# Init-data (seed)

`org.example.backend.seed.DataSeeder` fylder databasen ved opstart, når `seed.enabled=true`
(sat i `application-dev.properties`). Den kører kun, hvis databasen er tom.

## Parametre

| Property | Standard | Betydning |
|---|---|---|
| `seed.enabled` | `true` (dev) | Slår seederen til. Uden for dev-profilen er den slået fra. |
| `seed.reset` | `false` | `true` sletter **alle** data og seeder forfra. |
| `seed.history-from` | `2026-11-01` | Udstillinger før denne dato oprettes ikke. |
| `seed.today` | `2026-12-05` | Den dag, vi "står" på (se nedenfor). |
| `seed.random-seed` | `42` | Samme seed giver præcis samme data hver gang. |
| `seed.max-dogs-per-show` | `500` | Loft over tilmeldinger pr. udstilling. |
| `seed.dev-password` | `dkk1234` | Password for alle brugere med login. |

Eksempel i IntelliJ (Program arguments): `--seed.reset=true --seed.today=2026-12-06`

## Hvad findes på `seed.today`?

| Udstillingens dato | Data |
|---|---|
| Starter efter `today` | Kun praktisk info (InfoPost, Facility). Er udstillingen højst 14 dage væk, findes der også tilmeldinger, men uden katalognummer. |
| Starter i dag eller tidligere | Kataloget er offentliggjort: katalognumre, ringe, JudgingBlocks, StaffAssignments og DogShowings med planlagte tider. |
| En udstillingsdag før `today` | Resultater for den dag: Judging (karakter, placering, CK, BIK, kritik) og Award. Faktiske tider og 3-5 % udeblevne. |

Med standardværdierne er Ballerup (5.-6.12) offentliggjort, men uden resultater.
Med `seed.today=2026-12-06` har dag 1 resultater, mens dag 2 kun har katalog.

## Testbrugere

| Email | Rolle | Indhold |
|---|---|---|
| `admin@dkk.test` | admin | |
| `ejer@dkk.test` | hundeejer | Ejer 3 hunde fra den seneste udstilling med katalog |
| `foelger@dkk.test` | bruger | Følger 4 hunde fra samme udstilling |

Alle hunde har ejere (AppUser via `dog_owner`), men **udadtil vises kun opdrætteren** (`Breeder`: navn og fuld adresse),
som i DKK's online-katalog, der ikke længere viser ejeren. Cirka 30 % af hundene ejes af opdrætteren selv
(en AppUser med samme navn som opdrætteren; "EO" i det trykte katalog). Cirka 20 % af ejerne har email (`@example.com`) og password.

Alle opdrættere har `link = https://koebhund.dk`. Cirka 90 % af hundene har et kaldenavn (`Dog.nickname`), der passer til kønnet.
Genererede hunde bruger kaldenavnet fra stamtavlenavnet ("Bakkehusets Sky" kaldes Sky). Kaldenavnene trækkes med en
separat Random seedet på reg.nr., så de ikke påvirker resten af de genererede data.

## Filer

| Fil | Kilde |
|---|---|
| `breeds.csv` | DKK's gruppeinddeling 2025 (FCI-nr., gruppe, dansk og engelsk navn). Racer markeret "forbudt i Danmark" er udeladt. `koebhund_image`, `koebhund_link` og `description` kommer fra racens side på koebhund.dk (se nedenfor). |
| `dogs.csv` | Hundenavne, reg.nr., fødselsdato, køn og farve fra resultatlisten for Herning 8.11.2026. `champion`/`working` kommer fra championklasse/brugsklasse. |
| `critiques.csv` | Danske kritikker fra Herning 8.11.2026, opdelt på klassetype, køn og race. Engelske og svenske kritikker er sorteret fra, og alder i starten af teksten er fjernet. |
| `judges.csv` | Dommernavne fra Herning 8.11.2026. |
| `shows.csv` | Herning (7.-8.11) og fire klubudstillinger fra november, den fiktive "Ballerup - Cacib" (5.-6.12) samt officielle udstillinger januar-februar 2027 fra Hundeweb. |
| `venues.csv` | Haller. `verified=1` er slået op. `verified=0` har pladsholder-vej (hallens navn) og husnummer `0`, men rigtigt postnummer. |
| `organisations.csv` | DKK og de specialklubber, der optræder i `shows.csv`. |
| `dog_image_pool.csv` | Ekstra dog.ceo-billeder pr. mappe til genererede hunde (hvalpe m.m.). |

**Racer fra koebhund.dk:** 318 af 436 racer findes på koebhund.dk. For dem er `koebhund_image` en sti relativt til `breed.images.base-url` (racens bannerbillede), `koebhund_link` er racens side, og `description` er højst fire sætninger sammensat af siden: undertitel, første sætning af "Mentalitet" og "Behov" samt størrelse, hjemland, temperament, pelspleje og aktivitetsniveau. Farvevarianter (fx "Pudel, toy, grå/fawn") deler racens side. Racer uden side på koebhund.dk har tomme felter og intet racebillede.

**Billeder:** `image_path` i `breeds.csv` og `dogs.csv` er en sti relativt til `app.images.base-url` (fx `husky/n02110185_1469.jpg`), valgt fra dog.ceo med `scripts/gen_dog_images.py` (seed 42). Racer uden et dog.ceo-match har tom `image_path` (NULL). `image_path` i `breeds.csv` bruges kun til at finde billedpuljen til genererede hunde; racens eget billede er `koebhund_image`. Farve- og pelsvarianter deler racens billeder, og racer med få billeder genbruger dem. Billederne stammer fra Stanford Dogs/ImageNet og må kun bruges til undervisning.

Alle personer (ejere, opdrættere, ringpersonale, aspiranter og elever) er opdigtede, og det samme gælder deres adresser og telefonnumre.
Genererede hvalpe og supplerende hunde får kennelnavn fra en rigtig hund af samme race og et fiktivt reg.nr.

## Regler, data følger

- En JudgingBlock er race + køn + klasse. Rækkefølgen i ringen er race (FCI-gruppe, navn), hanner før tæver, klasse i `DogClass`-rækkefølge og hunde efter navn. Katalognumre følger samme rækkefølge.
- Tidsplan: 3 min pr. hund, 2 min til BIK pr. køn og 3 min til BIR pr. race. Alle ringe starter kl. 10.00.
- Store racer med hvalpe deles som i kataloget ("MINUS BABY/HVALP" i én ring, "BABY/HVALPE" i en anden). Har en specialklub færre racer end ringe, deles racerne på køn.
- Alle bedømmelser valideres mod `JudgingRules`. Antallet af regelbrud logges ved opstart og bør være 0.
