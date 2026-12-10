package org.example.backend.seed;

import org.example.backend.judging.JudgingFacts;
import org.example.backend.judging.JudgingRules;
import org.example.backend.model.Award;
import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.Facility;
import org.example.backend.model.InfoPost;
import org.example.backend.model.Judging;
import org.example.backend.model.Staff;
import org.example.backend.model.StaffAssignment;
import org.example.backend.model.enums.AwardType;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.enums.ShowType;
import org.example.backend.model.enums.StaffRole;
import org.example.backend.model.enums.Type;
import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.example.backend.model.show.VenueLocation;
import org.example.backend.seed.SeedRun.DogSeed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Bygger én udstilling ud fra en række i shows.csv.
 *
 * Synlighed (jf. seed.today):
 *  - start > today          : kun praktisk info. Tilmeldinger uden katalognr., hvis start er højst 14 dage væk.
 *  - start <= today         : kataloget er offentliggjort -> katalognr., ringe, blokke, DogShowings.
 *  - showdag < today        : resultater (Judging + Award) for den dag.
 */
class ShowBuilder {

    private static final Logger log = LoggerFactory.getLogger(ShowBuilder.class);

    private static final int MINUTES_PER_DOG = 3;
    private static final int BIK_MINUTES = 2;
    private static final int BIR_MINUTES = 3;
    private static final LocalTime RING_START = LocalTime.of(10, 0);
    private static final int ENTRIES_VISIBLE_DAYS_BEFORE = 14;
    private static final double REUSE_PROBABILITY = 0.35;
    private static final double PUPPY_SHARE = 0.10;

    private final SeedRun run;
    private final Random random;
    private final List<Dog> featuredDogs = new ArrayList<>();

    ShowBuilder(SeedRun run) {
        this.run = run;
        this.random = run.random;
    }

    /** Hunde fra den udstilling, der ligger tættest på "today" med katalog. Bruges til testbrugerne. */
    List<Dog> featuredDogs() {
        return featuredDogs;
    }

    /** @return false hvis udstillingen ligger før seed.history-from og derfor springes over. */
    boolean build(Map<String, String> row) {
        LocalDate start = LocalDate.parse(row.get("start_date"));
        LocalDate end = LocalDate.parse(row.get("end_date"));
        LocalDate today = run.props.getToday();
        if (start.isBefore(run.props.getHistoryFrom())) return false;

        DogShow show = new DogShow();
        show.setName(row.get("name"));
        show.setStartDate(start);
        show.setEndDate(end);
        show.setShowType(ShowType.valueOf(row.get("show_type")));
        show.setVenue(run.venues.get(row.get("venue")));
        show.setOrganisation(run.organisations.get(row.get("organisation")));
        run.em.persist(show);

        String venueKey = row.get("venue");
        String[] dayGroups = row.get("day_groups").isBlank() ? new String[0] : row.get("day_groups").split("\\|");
        List<ShowDay> days = new ArrayList<>();
        int dayNo = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            ShowDay day = new ShowDay();
            day.setShowDate(d);
            day.setDogShow(show);
            day.setDescription(dayDescription(start, end, dayNo, dayGroups));
            run.em.persist(day);
            days.add(day);
            addFacilities(day, venueKey, show.getShowType() == ShowType.INTERNATIONAL_CACIB);
            dayNo++;
        }
        addInfoPosts(show, days.get(0), venueKey);

        boolean catalogue = !start.isAfter(today);
        boolean entriesExist = catalogue || ChronoUnit.DAYS.between(today, start) <= ENTRIES_VISIBLE_DAYS_BEFORE;
        if (!entriesExist) return true;

        // ---- tilmeldinger
        int target = Math.min(Integer.parseInt(row.get("target_dogs")), run.props.getMaxDogsPerShow());
        Set<Breed> allowed = allowedBreeds(row.get("breeds"));
        if ("ALL".equals(row.get("breeds"))) allowed = pickBreedsFor(allowed, target);
        List<EntrySeed> entries = selectEntries(days, dayGroups, allowed, target);
        persistEntries(show, entries);

        if (catalogue) {
            int rings = Integer.parseInt(row.get("rings_per_day"));
            int catalogueNo = 1;
            List<Staff> judgePool = new ArrayList<>(run.judges);
            Collections.shuffle(judgePool, random);
            int judgeIndex = 0;
            for (int i = 0; i < days.size(); i++) {
                ShowDay day = days.get(i);
                List<EntrySeed> dayEntries = entries.stream().filter(e -> e.day == day).toList();
                if (dayEntries.isEmpty()) continue;
                DayResult dr = buildDay(show, day, venueKey, dayEntries, rings, catalogueNo, judgePool, judgeIndex);
                catalogueNo = dr.nextCatalogueNo;
                judgeIndex = dr.nextJudgeIndex;
                if (day.getShowDate().isBefore(today)) {
                    judgeDay(show, dayEntries);
                }
            }
            if (featuredDogs.isEmpty() || !start.isBefore(today.minusDays(1))) {
                featuredDogs.clear();
                entries.stream().filter(e -> !e.cls.isPuppy()).limit(7).forEach(e -> featuredDogs.add(e.dog.entity));
            }
        }
        log.info("Seed: {} {} – {} tilmeldinger{}", start, show.getName(), entries.size(),
                catalogue ? " (katalog)" : " (før katalog)");
        return true;
    }

    // ================================================================ tilmeldinger

    private static final class EntrySeed {
        DogSeed dog;
        DogClass cls;
        ShowDay day;
        Entry entry;
        DogShowing showing;
        JudgingBlock block;
        StaffAssignment judge;
        // resultat
        Grade grade;
        Integer classPlacement;
        boolean ck;
        Integer sexPlacement;
        Set<AwardType> awards = EnumSet.noneOf(AwardType.class);
    }

    private Set<Breed> allowedBreeds(String spec) {
        if ("ALL".equals(spec)) {
            return run.breeds.values().stream()
                    .filter(b -> !"Non-FCI".equals(b.getFciNumber()))
                    .collect(Collectors.toCollection(HashSet::new));
        }
        Set<Breed> set = new HashSet<>();
        for (String name : spec.split("\\|")) {
            Breed b = run.breeds.get(name);
            if (b != null) set.add(b);
        }
        return set;
    }

    /**
     * All-breed-udstilling: vælg et udsnit af racer (vægtet efter, hvor mange hunde racen har i puljen),
     * så racerne får realistiske klasser i stedet for én hund hver.
     */
    private Set<Breed> pickBreedsFor(Set<Breed> allowed, int target) {
        Map<Breed, Integer> counts = new HashMap<>();
        for (DogSeed d : run.candidates) {
            if (allowed.contains(d.breed)) counts.merge(d.breed, 1, Integer::sum);
        }
        List<Breed> pool = new ArrayList<>(counts.keySet());
        pool.sort(Comparator.comparing(Breed::getName));
        Set<Breed> chosen = new HashSet<>();
        int capacity = 0;
        while (capacity < target * 1.6 && !pool.isEmpty()) {
            int total = pool.stream().mapToInt(counts::get).sum();
            int r = random.nextInt(total);
            for (int i = 0; i < pool.size(); i++) {
                r -= counts.get(pool.get(i));
                if (r < 0) {
                    Breed b = pool.remove(i);
                    chosen.add(b);
                    capacity += counts.get(b);
                    break;
                }
            }
        }
        return chosen;
    }

    private List<EntrySeed> selectEntries(List<ShowDay> days, String[] dayGroups, Set<Breed> allowed, int target) {
        List<EntrySeed> result = new ArrayList<>();
        Set<DogSeed> inShow = new HashSet<>();
        int puppies = (int) Math.round(target * PUPPY_SHARE);
        int adults = target - puppies;

        List<DogSeed> fresh = run.candidates.stream()
                .filter(d -> d.entity == null && allowed.contains(d.breed))
                .collect(Collectors.toCollection(ArrayList::new));
        int freshIndex = 0;
        int guard = 0;
        while (result.size() < adults && guard++ < adults * 20) {
            DogSeed d = null;
            if (random.nextDouble() < REUSE_PROBABILITY && !run.usedDogs.isEmpty()) {
                DogSeed reuse = run.usedDogs.get(random.nextInt(run.usedDogs.size()));
                if (allowed.contains(reuse.breed) && !inShow.contains(reuse)) d = reuse;
            }
            if (d == null && freshIndex < fresh.size()) {
                d = fresh.get(freshIndex++);
            }
            if (d == null) {
                // Ikke nok rigtige hunde af racen: lav en ekstra voksen hund
                List<Breed> list = new ArrayList<>(allowed);
                list.sort(Comparator.comparing(Breed::getName)); // HashSet-rækkefølge er ikke stabil på tværs af maskiner
                Breed b = list.get(random.nextInt(list.size()));
                LocalDate birth = days.get(0).getShowDate().minusMonths(10 + random.nextInt(80)).minusDays(random.nextInt(28));
                d = run.syntheticDog(b, birth, random.nextBoolean() ? Sex.M : Sex.F);
            }
            ShowDay day = dayFor(d.breed, days, dayGroups);
            DogClass cls = SeedRun.classFor(d, day.getShowDate());
            if (cls == null || cls.isPuppy() || inShow.contains(d)) continue;
            result.add(newEntrySeed(d, cls, day));
            inShow.add(d);
        }

        // Hvalpe: genereres i racer, der allerede er med
        List<Breed> present = result.stream().map(e -> e.dog.breed).distinct().toList();
        for (int i = 0; i < puppies && !present.isEmpty(); i++) {
            Breed b = present.get(random.nextInt(present.size()));
            ShowDay day = dayFor(b, days, dayGroups);
            LocalDate birth = day.getShowDate().minusMonths(3 + random.nextInt(6)).minusDays(random.nextInt(25));
            DogSeed pup = run.syntheticDog(b, birth, random.nextBoolean() ? Sex.M : Sex.F);
            DogClass cls = SeedRun.classFor(pup, day.getShowDate());
            if (cls == null || !cls.isPuppy()) continue;
            result.add(newEntrySeed(pup, cls, day));
        }
        return result;
    }

    private EntrySeed newEntrySeed(DogSeed d, DogClass cls, ShowDay day) {
        EntrySeed e = new EntrySeed();
        e.dog = d;
        e.cls = cls;
        e.day = day;
        return e;
    }

    /** Flerdagsudstillinger fordeler FCI-grupperne på dagene (fx 1,4,6,8,9 | 2,3,5,7,10). */
    private ShowDay dayFor(Breed breed, List<ShowDay> days, String[] dayGroups) {
        if (days.size() == 1 || dayGroups.length == 0) return days.get(0);
        String group = String.valueOf(breed.getFciGroup().getFciGroupNumber());
        for (int i = 0; i < dayGroups.length && i < days.size(); i++) {
            for (String g : dayGroups[i].split(",")) {
                if (g.trim().equals(group)) return days.get(i);
            }
        }
        return days.get(days.size() - 1);
    }

    private void persistEntries(DogShow show, List<EntrySeed> entries) {
        LocalDate start = show.getStartDate();
        for (EntrySeed e : entries) {
            Entry entry = new Entry();
            entry.setDog(run.ensurePersisted(e.dog));
            entry.setShowDay(e.day);
            entry.setDogClass(e.cls);
            entry.setRegisteredAtDateTime(start.minusDays(14 + random.nextInt(50))
                    .atTime(7 + random.nextInt(16), random.nextInt(60)));
            e.entry = entry;
        }
        // Tilmeldingsnummer følger tilmeldingstidspunktet på tværs af hele udstillingen
        List<EntrySeed> byTime = new ArrayList<>(entries);
        byTime.sort(Comparator.comparing(x -> x.entry.getRegisteredAtDateTime()));
        int no = 1;
        for (EntrySeed e : byTime) {
            e.entry.setEntryNumber(no++);
            run.em.persist(e.entry);
        }
    }

    // ================================================================ katalog: ringe og blokke

    private record DayResult(int nextCatalogueNo, int nextJudgeIndex) {}

    /** En race (eller hvalpedelen af en race, hvis den er lagt i en anden ring). */
    private static final class BreedPart {
        Breed breed;
        List<EntrySeed> entries = new ArrayList<>();
        boolean puppiesOnly;
    }

    private DayResult buildDay(DogShow show, ShowDay day, String venueKey, List<EntrySeed> dayEntries, int ringCount,
                               int catalogueNo, List<Staff> judgePool, int judgeIndex) {
        // Racer i FCI-gruppe- og navneorden
        Map<Breed, List<EntrySeed>> byBreed = new TreeMap<>(Comparator
                .comparingInt((Breed b) -> b.getFciGroup().getFciGroupNumber())
                .thenComparing(Breed::getName));
        for (EntrySeed e : dayEntries) byBreed.computeIfAbsent(e.dog.breed, k -> new ArrayList<>()).add(e);

        List<BreedPart> parts = new ArrayList<>();
        List<BreedPart> puppyParts = new ArrayList<>();
        for (Map.Entry<Breed, List<EntrySeed>> be : byBreed.entrySet()) {
            List<EntrySeed> all = be.getValue();
            long puppyCount = all.stream().filter(e -> e.cls.isPuppy()).count();
            BreedPart main = new BreedPart();
            main.breed = be.getKey();
            // Store racer med hvalpe deles som i kataloget: "MINUS BABY/HVALP" i én ring, "BABY/HVALPE" i en anden
            boolean fewBreeds = byBreed.size() < ringCount;
            if (!fewBreeds && ringCount > 1 && all.size() >= 25 && puppyCount >= 3) {
                BreedPart pups = new BreedPart();
                pups.breed = be.getKey();
                pups.puppiesOnly = true;
                for (EntrySeed e : all) (e.cls.isPuppy() ? pups.entries : main.entries).add(e);
                puppyParts.add(pups);
            } else {
                main.entries.addAll(all);
            }
            parts.add(main);
        }

        // Få racer men flere ringe (typisk specialklub): del store racer på køn, hanner og tæver i hver sin ring
        if (parts.size() + puppyParts.size() < ringCount) {
            List<BreedPart> split = new ArrayList<>();
            for (BreedPart p : parts) {
                if (p.entries.size() >= 12) {
                    for (Sex sex : Sex.values()) {
                        BreedPart half = new BreedPart();
                        half.breed = p.breed;
                        half.puppiesOnly = p.puppiesOnly;
                        p.entries.stream().filter(e -> e.dog.sex == sex).forEach(half.entries::add);
                        if (!half.entries.isEmpty()) split.add(half);
                    }
                } else {
                    split.add(p);
                }
            }
            parts = split;
        }

        int n = Math.max(1, Math.min(ringCount, parts.size() + puppyParts.size()));
        List<List<BreedPart>> ringParts = new ArrayList<>();
        for (int i = 0; i < n; i++) ringParts.add(new ArrayList<>());
        int total = parts.stream().mapToInt(p -> p.entries.size()).sum()
                + puppyParts.stream().mapToInt(p -> p.entries.size()).sum();
        double perRing = (double) total / n;
        int ri = 0;
        int load = 0;
        int[] loads = new int[n];
        for (int i = 0; i < parts.size(); i++) {
            BreedPart p = parts.get(i);
            int remainingParts = parts.size() - i;
            int remainingRings = n - ri;
            if (ri < n - 1 && load > 0 && (load + p.entries.size() / 2.0 > perRing || remainingParts <= remainingRings - 1)) {
                ri++;
                load = 0;
            }
            ringParts.get(ri).add(p);
            load += p.entries.size();
            loads[ri] += p.entries.size();
        }
        for (BreedPart pups : puppyParts) {
            int home = -1;
            for (int i = 0; i < n; i++) {
                for (BreedPart bp : ringParts.get(i)) if (bp.breed == pups.breed) home = i;
            }
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (i != home && (best < 0 || loads[i] < loads[best])) best = i;
            }
            if (best < 0) best = Math.max(home, 0);
            ringParts.get(best).add(pups);
            loads[best] += pups.entries.size();
        }

        List<VenueLocation> locations = run.venueLocations.get(venueKey);
        boolean international = show.getShowType() == ShowType.INTERNATIONAL_CACIB;
        int aspirantRing = international ? random.nextInt(n) : -1;
        int elevRing = international && n > 2 ? (aspirantRing + 1 + random.nextInt(n - 1)) % n : -1;

        for (int r = 0; r < n; r++) {
            Ring ring = new Ring();
            ring.setShowDay(day);
            ring.setRingName("Ring " + (r + 1));
            ring.setLocation(locations.get(r % locations.size()));
            run.em.persist(ring);

            Staff judge = judgePool.get(judgeIndex++ % judgePool.size());
            Staff staff1 = run.ringStaff.get(random.nextInt(run.ringStaff.size()));
            Staff staff2 = run.ringStaff.get(random.nextInt(run.ringStaff.size()));
            Staff trainee = run.trainees.get(random.nextInt(run.trainees.size()));
            Breed traineeBreed = (r == aspirantRing || r == elevRing) ? ringParts.get(r).get(0).breed : null;
            StaffRole traineeRole = r == aspirantRing ? StaffRole.aspirant : StaffRole.elev;

            LocalTime clock = RING_START;
            int sortOrder = 1;
            for (BreedPart part : ringParts.get(r)) {
                for (Sex sex : List.of(Sex.M, Sex.F)) {
                    boolean anyInSex = false;
                    for (DogClass cls : DogClass.values()) {
                        List<EntrySeed> blockEntries = part.entries.stream()
                                .filter(e -> e.dog.sex == sex && e.cls == cls)
                                .sorted(Comparator.comparing(e -> e.dog.name))
                                .toList();
                        if (blockEntries.isEmpty()) continue;
                        anyInSex = true;

                        JudgingBlock block = new JudgingBlock();
                        block.setRing(ring);
                        block.setSortOrder(sortOrder++);
                        block.setBreed(part.breed);
                        block.setSex(sex);
                        block.setDogClass(cls);
                        block.setGradeScale(cls.scale());
                        block.setPlannedStart(clock);
                        run.em.persist(block);

                        StaffAssignment judgeAssignment = assign(judge, StaffRole.dommer, day, block);
                        assign(staff1, StaffRole.ringpersonale, day, block);
                        if (staff2 != staff1) assign(staff2, StaffRole.ringpersonale, day, block);
                        if (traineeBreed == part.breed) assign(trainee, traineeRole, day, block);

                        for (EntrySeed e : blockEntries) {
                            e.entry.setCatalogueNumber(catalogueNo++);
                            DogShowing showing = new DogShowing();
                            showing.setEntry(e.entry);
                            showing.setJudgingBlock(block);
                            showing.setPlannedEntrance(clock);
                            showing.setAbsent(false);
                            run.em.persist(showing);
                            e.showing = showing;
                            e.block = block;
                            e.judge = judgeAssignment;
                            clock = clock.plusMinutes(MINUTES_PER_DOG);
                        }
                    }
                    if (anyInSex) clock = clock.plusMinutes(BIK_MINUTES);
                }
                if (!part.puppiesOnly) clock = clock.plusMinutes(BIR_MINUTES);
            }
        }
        return new DayResult(catalogueNo, judgeIndex);
    }

    private StaffAssignment assign(Staff staff, StaffRole role, ShowDay day, JudgingBlock block) {
        StaffAssignment a = new StaffAssignment();
        a.setStaff(staff);
        a.setRole(role);
        a.setShowDay(day);
        a.setJudgingBlock(block);
        run.em.persist(a);
        return a;
    }

    // ================================================================ resultater

    private void judgeDay(DogShow show, List<EntrySeed> dayEntries) {
        double absentRate = 0.03 + random.nextDouble() * 0.02;

        // Faktiske tider: hver ring får sin egen forsinkelse, der vokser hen over dagen
        Map<Ring, List<JudgingBlock>> blocksByRing = new LinkedHashMap<>();
        Map<JudgingBlock, List<EntrySeed>> byBlock = new LinkedHashMap<>();
        for (EntrySeed e : dayEntries) {
            byBlock.computeIfAbsent(e.block, k -> new ArrayList<>()).add(e);
        }
        for (JudgingBlock b : byBlock.keySet()) blocksByRing.computeIfAbsent(b.getRing(), k -> new ArrayList<>()).add(b);
        for (List<JudgingBlock> blocks : blocksByRing.values()) {
            blocks.sort(Comparator.comparingInt(JudgingBlock::getSortOrder));
            int delay = random.nextInt(6);
            for (JudgingBlock b : blocks) {
                delay = Math.max(-5, delay + random.nextInt(5) - 1);
                LocalTime actual = b.getPlannedStart().plusMinutes(delay);
                b.setActualStart(actual);
                LocalTime t = actual;
                for (EntrySeed e : byBlock.get(b)) {
                    if (random.nextDouble() < absentRate) {
                        e.showing.setAbsent(true);
                        continue;
                    }
                    e.showing.setActualEntrance(t);
                    t = t.plusMinutes(MINUTES_PER_DOG - 1 + random.nextInt(3));
                }
            }
        }

        // Bedømmelse pr. race pr. køn
        Map<Breed, List<EntrySeed>> byBreed = new LinkedHashMap<>();
        for (EntrySeed e : dayEntries) {
            if (!e.showing.isAbsent()) byBreed.computeIfAbsent(e.dog.breed, k -> new ArrayList<>()).add(e);
        }
        boolean international = show.getShowType() == ShowType.INTERNATIONAL_CACIB;
        for (List<EntrySeed> breedEntries : byBreed.values()) {
            // EnumMap: fast rækkefølge (M, F). HashMap ville følge identity-hashCode og give forskellige BIR/BIM pr. maskine
            Map<Sex, EntrySeed> bikWinners = new EnumMap<>(Sex.class);
            Map<Sex, EntrySeed> babyWinners = new EnumMap<>(Sex.class);
            Map<Sex, EntrySeed> puppyWinners = new EnumMap<>(Sex.class);
            for (Sex sex : Sex.values()) {
                List<EntrySeed> sexEntries = breedEntries.stream().filter(e -> e.dog.sex == sex).toList();
                for (DogClass cls : DogClass.values()) {
                    List<EntrySeed> classEntries = sexEntries.stream().filter(e -> e.cls == cls).toList();
                    if (classEntries.isEmpty()) continue;
                    judgeClass(classEntries, cls);
                    if (cls.isPuppy()) {
                        for (EntrySeed e : classEntries) {
                            if (Integer.valueOf(1).equals(e.classPlacement)) {
                                e.sexPlacement = 1;
                                (cls == DogClass.BABY ? babyWinners : puppyWinners).put(sex, e);
                            }
                        }
                    }
                }
                EntrySeed winner = bestInSex(sexEntries, international);
                if (winner != null) bikWinners.put(sex, winner);
            }
            awardBreed(bikWinners, AwardType.BIR, AwardType.BIM);
            awardBreed(babyWinners, AwardType.BEST_BABY_IN_BREED, null);
            awardBreed(puppyWinners, AwardType.BEST_PUPPY_IN_BREED, null);
        }

        for (EntrySeed e : dayEntries) {
            if (!e.showing.isAbsent()) persistJudging(show, e, dayEntries);
        }
    }

    private void judgeClass(List<EntrySeed> classEntries, DogClass cls) {
        for (EntrySeed e : classEntries) e.grade = randomGrade(cls);
        List<EntrySeed> competing = new ArrayList<>();
        if (cls.isPuppy()) {
            classEntries.stream().filter(e -> e.grade == Grade.SAERDELES_LOVENDE).forEach(competing::add);
        } else {
            List<EntrySeed> exc = classEntries.stream().filter(e -> e.grade == Grade.EXCELLENT).toList();
            competing.addAll(exc);
            if (exc.size() < 4) {
                classEntries.stream().filter(e -> e.grade == Grade.VERY_GOOD).forEach(competing::add);
            }
        }
        // Excellent før Very Good, ellers tilfældig rækkefølge
        Collections.shuffle(competing, random);
        competing.sort(Comparator.comparingInt(e -> e.grade.ordinal()));
        for (int i = 0; i < competing.size() && i < 4; i++) {
            competing.get(i).classPlacement = i + 1;
        }
        if (!cls.isPuppy()) {
            for (EntrySeed e : classEntries) {
                if (e.grade != Grade.EXCELLENT) continue;
                double p = e.classPlacement == null ? 0.2 : e.classPlacement == 1 ? 0.85 : 0.55;
                e.ck = random.nextDouble() < p;
            }
            awardClassCert(classEntries, cls, DogClass.JUNIOR, AwardType.JUNIOR_CERT, AwardType.JUNIOR_RES_CERT);
            awardClassCert(classEntries, cls, DogClass.VETERAN, AwardType.VETERAN_CERT, AwardType.VETERAN_RES_CERT);
        }
    }

    private void awardClassCert(List<EntrySeed> classEntries, DogClass cls, DogClass target, AwardType cert, AwardType res) {
        if (cls != target) return;
        List<EntrySeed> ranked = classEntries.stream()
                .filter(e -> e.ck && e.classPlacement != null)
                .sorted(Comparator.comparingInt(e -> e.classPlacement))
                .toList();
        if (!ranked.isEmpty()) ranked.get(0).awards.add(cert);
        if (ranked.size() > 1) ranked.get(1).awards.add(res);
    }

    private Grade randomGrade(DogClass cls) {
        double r = random.nextDouble();
        if (cls.isPuppy()) {
            return r < 0.80 ? Grade.SAERDELES_LOVENDE : r < 0.97 ? Grade.LOVENDE : Grade.MINDRE_LOVENDE;
        }
        if (r < 0.85) return Grade.EXCELLENT;
        if (r < 0.96) return Grade.VERY_GOOD;
        if (r < 0.985) return Grade.GOOD;
        if (r < 0.99) return Grade.SUFFICIENT;
        if (r < 0.995) return Grade.CANNOT_BE_JUDGED;
        return Grade.DISQUALIFIED;
    }

    /** BIK: alle voksne med CK i kønnet. Placerer 1-4 og fordeler CAC/CACIB. Returnerer BIK-vinderen. */
    private EntrySeed bestInSex(List<EntrySeed> sexEntries, boolean international) {
        List<EntrySeed> ck = sexEntries.stream().filter(e -> e.ck).collect(Collectors.toCollection(ArrayList::new));
        if (ck.isEmpty()) return null;
        Map<EntrySeed, Double> score = new HashMap<>();
        for (EntrySeed e : ck) score.put(e, classWeight(e.cls) * (0.5 + random.nextDouble()));
        ck.sort(Comparator.comparingDouble((EntrySeed e) -> score.get(e)).reversed());
        for (int i = 0; i < ck.size() && i < 4; i++) ck.get(i).sexPlacement = i + 1;

        // CAC: ikke til champions (DKCH), højst placerede certifikatberettigede hund får det
        List<EntrySeed> cacEligible = ck.stream().filter(e -> e.cls != DogClass.CHAMPION).toList();
        if (!cacEligible.isEmpty()) cacEligible.get(0).awards.add(AwardType.CAC);
        if (cacEligible.size() > 1) cacEligible.get(1).awards.add(AwardType.RES_CAC);

        if (international) {
            List<EntrySeed> cacibEligible = ck.stream().filter(e -> e.cls.cacibEligible()).toList();
            if (!cacibEligible.isEmpty()) cacibEligible.get(0).awards.add(AwardType.CACIB);
            if (cacibEligible.size() > 1) cacibEligible.get(1).awards.add(AwardType.RES_CACIB);
        }
        return ck.get(0);
    }

    private double classWeight(DogClass cls) {
        return switch (cls) {
            case CHAMPION -> 1.0;
            case AABEN, BRUGS -> 0.85;
            case MELLEM -> 0.75;
            case JUNIOR, VETERAN -> 0.65;
            default -> 0.5;
        };
    }

    /** BIR/BIM (eller Bedste baby/hvalp) mellem vinderne af hvert køn. */
    private void awardBreed(Map<Sex, EntrySeed> winners, AwardType first, AwardType second) {
        if (winners.isEmpty()) return;
        List<EntrySeed> list = new ArrayList<>(winners.values());
        Collections.shuffle(list, random);
        list.get(0).awards.add(first);
        if (second != null && list.size() > 1) list.get(1).awards.add(second);
    }

    private void persistJudging(DogShow show, EntrySeed e, List<EntrySeed> dayEntries) {
        Judging j = new Judging();
        j.setDogShowing(e.showing);
        j.setGrade(e.grade);
        j.setJudge(e.judge);
        j.setClassPlacement(e.classPlacement);
        j.setHasCk(e.ck);
        j.setSexPlacement(e.sexPlacement);
        j.setCritique(critiqueFor(e));
        j.setJudgedAt(LocalDateTime.of(e.day.getShowDate(), e.showing.getActualEntrance().plusMinutes(2)));
        for (AwardType t : e.awards) {
            Award a = new Award();
            a.setAwardType(t);
            j.addAward(a);
        }
        run.em.persist(j);
        run.judgingCount++;

        // Egenkontrol mod projektets egne regler
        long excellentInClass = dayEntries.stream()
                .filter(o -> o.block == e.block && o.grade == Grade.EXCELLENT)
                .count();
        JudgingFacts facts = new JudgingFacts(e.cls, e.grade, e.ck, e.classPlacement, e.sexPlacement, show.getShowType());
        List<String> errors = JudgingRules.validate(facts, e.awards, (int) excellentInClass);
        if (!errors.isEmpty()) {
            run.ruleViolations++;
            if (run.ruleViolations <= 10) log.warn("Seed-regelbrud for {}: {}", e.dog.name, errors);
        }
    }

    private String critiqueFor(EntrySeed e) {
        String bucket = switch (e.cls) {
            case BABY -> "BABY";
            case HVALP -> "HVALP";
            case JUNIOR -> "JUNIOR";
            case VETERAN -> "VETERAN";
            default -> "VOKSEN";
        };
        List<String[]> pool = run.critiques.getOrDefault(bucket + "|" + e.dog.sex.name(), List.of());
        if (pool.isEmpty()) return null;
        String breedName = e.dog.breed.getName();
        List<String[]> sameBreed = pool.stream().filter(c -> c[0].equalsIgnoreCase(breedName)).toList();
        List<String[]> source = !sameBreed.isEmpty() && random.nextDouble() < 0.7 ? sameBreed : pool;
        return source.get(random.nextInt(source.size()))[1];
    }

    // ================================================================ praktisk info

    private String dayDescription(LocalDate start, LocalDate end, int dayNo, String[] dayGroups) {
        if (start.equals(end)) return "Udstilling";
        String groups = dayNo < dayGroups.length ? " – FCI-gruppe " + dayGroups[dayNo].replace(",", ", ") : "";
        return "Dag " + (dayNo + 1) + groups;
    }

    private void addFacilities(ShowDay day, String venueKey, boolean large) {
        List<VenueLocation> locations = run.venueLocations.get(venueKey);
        VenueLocation main = locations.get(0);
        VenueLocation last = locations.get(locations.size() - 1);
        facility(day, "Parkering", Type.outdoor, last);
        facility(day, "Sekretariat", Type.indoor, main);
        facility(day, "Cafeteria", Type.indoor, main);
        facility(day, "Toiletter", Type.indoor, main);
        if (large) {
            facility(day, "Dyrlæge", Type.indoor, main);
            facility(day, "Fodersponsor-stand", Type.indoor, locations.get(Math.min(1, locations.size() - 1)));
            facility(day, "Luftegård", Type.outdoor, last);
        }
    }

    private void facility(ShowDay day, String name, Type type, VenueLocation location) {
        Facility f = new Facility();
        f.setName(name);
        f.setType(type);
        f.setLocation(location);
        f.setShowDay(day);
        run.em.persist(f);
    }

    private void addInfoPosts(DogShow show, ShowDay firstDay, String venueKey) {
        LocalDate today = run.props.getToday();
        LocalDate announced = show.getStartDate().minusDays(60);
        if (announced.isAfter(today)) announced = today.minusDays(1);
        LocalDateTime publishedAt = announced.atTime(12, 0);
        String venue = show.getVenue().getName();
        boolean dkk = show.getShowType() == ShowType.INTERNATIONAL_CACIB;

        info(firstDay, "Velkommen til " + show.getName(),
                "Indgangene åbner kl. 08.30, og bedømmelserne starter kl. 10.00 i alle ringe. "
                        + (dkk ? "Konkurrencerne i Store Ring begynder ca. kl. 16.00. " : "")
                        + "Husk vaccinationsattest og stamtavle. Ret til ændringer forbeholdes.",
                publishedAt);
        info(firstDay, "Parkering og ankomst",
                "Der er gratis parkering ved " + venue + ". Følg skiltningen til udstillerparkeringen, "
                        + "og hold din hund i snor på hele området.",
                publishedAt.plusDays(2));
        if (dkk) {
            info(firstDay, "Katalog og resultater",
                    "Udstillingskataloget offentliggøres, når dørene åbner kl. 08.30 på første udstillingsdag. "
                            + "Resultaterne opdateres live, efterhånden som racerne er bedømt.",
                    publishedAt.plusDays(5));
        }
    }

    private void info(ShowDay day, String title, String body, LocalDateTime publishedAt) {
        InfoPost p = new InfoPost();
        p.setTitle(title);
        p.setBody(body);
        p.setPublishedAt(publishedAt);
        p.setShowDay(day);
        run.em.persist(p);
    }
}
