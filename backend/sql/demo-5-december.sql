-- =====================================================================
-- Demo: udstillingsdagen 5. december 2026 er i gang.
--
-- Udgangspunkt (efter seed): kataloget for 5/12 er offentliggjort,
-- men ingen hunde er bedømt.
--
-- Scriptet bedømmer den første halvdel af hundene i hver ring (i den
-- rækkefølge de går ind: blok -> katalognummer). Hver hund tager 1 minut
-- længere end planlagt, så ringen er N minutter bagud efter N hunde.
-- Tidsestimatoren (/api/delay/...) ser forskellen mellem judged_at og
-- planen og skubber de resterende hundes forventede tider.
--
-- Fjern data igen med demo-5-december-reset.sql.
--
-- Tidszoner (#162): planned_entrance/actual_entrance er lokal dansk tid
-- (TIME uden zone), men judging.judged_at er et Instant og gemmes i UTC.
-- 5/12 er vintertid (CET = UTC+1), så judged_at = lokal tid - 1 time.
-- =====================================================================

-- judged_at skrives nedenfor som tekst med eksplicit '+00:00'.
-- MySQL omregner en tekst med offset til sessionens tidszone, før den
-- gemmes i en DATETIME-kolonne; derfor sættes sessionen midlertidigt til
-- UTC (nulstilles nederst). Kommandoen står i en MySQL-"versionskommentar"
-- (/*!40103 ... */, samme trick som mysqldump): MySQL udfører den, H2 ser
-- den som en kommentar. H2 har judged_at som TIMESTAMP WITH TIME ZONE og
-- læser '+00:00' direkte. Resultatet er samme øjeblik i begge databaser.
/*!40103 SET time_zone = '+00:00' */;

DROP TABLE IF EXISTS demo_judged;

-- 1) Vælg hundene og beregn deres tider
CREATE TABLE demo_judged AS
SELECT x.dog_showing_id,
       x.judging_block_id,
       x.grade_scale,
       x.catalogue_number,
       -- hund nr. k i ringen kommer k minutter for sent ind
       TIMESTAMPADD(MINUTE, x.rn, CAST(CONCAT(x.show_date, ' ', x.planned_entrance) AS DATETIME)) AS entered_at
FROM (
    SELECT ds.dog_showing_id,
           ds.planned_entrance,
           jb.judging_block_id,
           jb.grade_scale,
           e.catalogue_number,
           sd.show_date,
           ROW_NUMBER() OVER (PARTITION BY r.ring_id ORDER BY jb.sort_order, e.catalogue_number) AS rn,
           COUNT(*)     OVER (PARTITION BY r.ring_id)                                            AS cnt
    FROM dog_showing ds
    JOIN judging_block jb ON jb.judging_block_id = ds.judging_block_id
    JOIN ring r           ON r.ring_id = jb.ring_id
    JOIN show_day sd      ON sd.show_day_id = r.show_day_id
    JOIN entry e          ON e.entry_id = ds.entry_id
    WHERE sd.show_date = '2026-12-05'
      AND ds.absent = FALSE
) x
WHERE x.rn <= x.cnt / 2;

-- 2) Hvornår hunden faktisk kom ind i ringen
UPDATE dog_showing
SET actual_entrance = (SELECT CAST(d.entered_at AS TIME)
                       FROM demo_judged d
                       WHERE d.dog_showing_id = dog_showing.dog_showing_id)
WHERE dog_showing_id IN (SELECT dog_showing_id FROM demo_judged);

-- 3) Bedømmelserne. judged_at = 2 min efter indgang (samme som seedet),
--    omregnet fra dansk vintertid til UTC: TIMESTAMPADD(HOUR, -1, ...).
--    Ca. hver 7. hund får næstbedste kvalitet; ca. hver 3. Excellent får CK.
INSERT INTO judging (dog_showing_id, staff_assignment_id, grade, has_ck, critique, judged_at)
SELECT d.dog_showing_id,
       (SELECT MIN(sa.staff_assignment_id)
        FROM staff_assignment sa
        WHERE sa.judging_block_id = d.judging_block_id
          AND sa.staff_assignment_role = 'dommer'),
       CASE
           WHEN d.grade_scale = 'PUPPY' THEN CASE WHEN MOD(d.catalogue_number, 7) = 0 THEN 'LOVENDE' ELSE 'SAERDELES_LOVENDE' END
           ELSE CASE WHEN MOD(d.catalogue_number, 7) = 0 THEN 'VERY_GOOD' ELSE 'EXCELLENT' END
       END,
       (d.grade_scale <> 'PUPPY' AND MOD(d.catalogue_number, 7) <> 0 AND MOD(d.catalogue_number, 3) = 0),
       'Velbygget hund i god kondition. Gode bevægelser fra siden. Fremvist godt. (demo)',
       -- lokal tid (CET) - 1 time = UTC; '+00:00' fortæller databasen at det er UTC
       CONCAT(TIMESTAMPADD(HOUR, -1, TIMESTAMPADD(MINUTE, 2, d.entered_at)), '+00:00')
FROM demo_judged d;

DROP TABLE demo_judged;

-- Sessionens tidszone tilbage til serverens standard
/*!40103 SET time_zone = DEFAULT */;
