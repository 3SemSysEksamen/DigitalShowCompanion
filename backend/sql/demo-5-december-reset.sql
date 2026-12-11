-- =====================================================================
-- Fjerner demo-bedømmelserne fra demo-5-december.sql igen, så
-- 5. december 2026 er tilbage til "katalog offentliggjort, intet bedømt".
--
-- Seedet laver aldrig bedømmelser for 5/12, så alt der fjernes her,
-- stammer fra demoen (eller er lavet manuelt den dag).
-- =====================================================================

DROP TABLE IF EXISTS demo_judged;

DELETE FROM award
WHERE judging_id IN (
    SELECT j.judging_id
    FROM judging j
    JOIN dog_showing ds   ON ds.dog_showing_id = j.dog_showing_id
    JOIN judging_block jb ON jb.judging_block_id = ds.judging_block_id
    JOIN ring r           ON r.ring_id = jb.ring_id
    JOIN show_day sd      ON sd.show_day_id = r.show_day_id
    WHERE sd.show_date = '2026-12-05');

DELETE FROM judging
WHERE dog_showing_id IN (
    SELECT ds.dog_showing_id
    FROM dog_showing ds
    JOIN judging_block jb ON jb.judging_block_id = ds.judging_block_id
    JOIN ring r           ON r.ring_id = jb.ring_id
    JOIN show_day sd      ON sd.show_day_id = r.show_day_id
    WHERE sd.show_date = '2026-12-05');

UPDATE dog_showing
SET actual_entrance = NULL
WHERE judging_block_id IN (
    SELECT jb.judging_block_id
    FROM judging_block jb
    JOIN ring r      ON r.ring_id = jb.ring_id
    JOIN show_day sd ON sd.show_day_id = r.show_day_id
    WHERE sd.show_date = '2026-12-05');
