-- =====================================================================
-- Engangsmigrering (#162): judging.judged_at fra lokal dansk tid til UTC.
--
-- Før #162 var Judging.judgedAt en LocalDateTime, så eksisterende rækker
-- i MySQL er gemt som dansk vægur-tid (fx 10:17). Nu er feltet et Instant,
-- og Hibernate læser kolonnen som UTC. Uden migrering vises gamle
-- bedømmelser 1 time (vintertid) eller 2 timer (sommertid) for sent.
--
-- HVORNÅR: Kun på databaser med data fra før #162, der IKKE seedes forfra
-- (docker/prod med ddl-auto=update). Dev (create-drop) og H2/ci seedes
-- forfra og skal ikke migreres. Alternativ: nulstil og seed forfra
-- (seed.reset=true), så er der intet at migrere.
--
-- KØR PRÆCIS ÉN GANG, mens den gamle version stadig kører eller backend
-- er stoppet, dvs. før den nye version har skrevet rækker i UTC. Kører
-- scriptet to gange, flyttes tiderne 1-2 timer for tidligt.
-- Tag backup først (mysqldump), og kør det ikke uden gruppens aftale.
-- =====================================================================

-- Tjek først at MySQL kender tidszonen (kræver indlæste tidszonetabeller,
-- fx mysql_tzinfo_to_sql). Giver den NULL, så brug alternativet nederst.
SELECT CONVERT_TZ('2026-12-05 10:17:00', 'Europe/Copenhagen', 'UTC') AS skal_vaere_09_17;

-- Se hvad der ændres
SELECT judging_id,
       judged_at                                          AS lokal_tid,
       CONVERT_TZ(judged_at, 'Europe/Copenhagen', 'UTC')  AS utc
FROM judging
WHERE judged_at IS NOT NULL
ORDER BY judging_id
LIMIT 20;

-- Selve migreringen (CONVERT_TZ håndterer sommer-/vintertid)
UPDATE judging
SET judged_at = CONVERT_TZ(judged_at, 'Europe/Copenhagen', 'UTC')
WHERE judged_at IS NOT NULL;

-- ---------------------------------------------------------------------
-- Alternativ uden tidszonetabeller: alle seed-/demo-data ligger i
-- november-december (vintertid, CET = UTC+1), så 1 time kan trækkes fra.
-- Brug KUN dette, hvis alle rækker er fra vintertid (tjek med SELECT
-- MIN(judged_at), MAX(judged_at) FROM judging) — sommertid er UTC+2.
--
-- UPDATE judging
-- SET judged_at = TIMESTAMPADD(HOUR, -1, judged_at)
-- WHERE judged_at IS NOT NULL;
-- ---------------------------------------------------------------------
