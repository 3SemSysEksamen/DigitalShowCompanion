package org.example.backend.seed;

import jakarta.persistence.EntityManager;
import org.example.backend.model.AppUser;
import org.example.backend.model.Breed;
import org.example.backend.model.Breeder;
import org.example.backend.model.Dog;
import org.example.backend.model.DogRegistrationNumber;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.Organisation;
import org.example.backend.model.Staff;
import org.example.backend.model.address.Address;
import org.example.backend.model.address.Country;
import org.example.backend.model.address.PostalCode;
import org.example.backend.model.enums.AppUserRole;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.show.Venue;
import org.example.backend.model.show.VenueLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Én kørsel af init-data. Holder fælles tilstand (opslag, hundepulje, ejere) og delegerer udstillingerne
 * til {@link ShowBuilder}. Kører inde i én transaktion, startet af {@link DataSeeder}.
 */
class SeedRun {

    private static final Logger log = LoggerFactory.getLogger(SeedRun.class);

    static final String[] FCI_GROUP_NAMES = {
            "Hyrde- og kvæghunde",
            "Pinschere og schnauzere, molosser og schweiziske sennenhunde",
            "Terriere",
            "Gravhunde",
            "Spidshunde og racer af urtypen",
            "Drivende hunde, sporhunde og beslægtede racer",
            "Stående jagthunde",
            "Apporterende hunde, søgende hunde og vandhunde",
            "Selskabshunde",
            "Mynder"};

    /** Alle opdrættere linker til DKK's hvalpeformidling. */
    static final String BREEDER_LINK = "https://koebhund.dk";
    private static final double NICKNAME_SHARE = 0.90;

    final EntityManager em;
    final SeedProperties props;
    final Random random;
    final String passwordHash;

    final Map<String, Country> countries = new HashMap<>();
    final Map<String, PostalCode> postalCodes = new HashMap<>();
    final Map<Integer, FCIGroup> groups = new HashMap<>();
    final Map<String, Breed> breeds = new LinkedHashMap<>();
    final Map<String, Organisation> organisations = new HashMap<>();
    final Map<String, Venue> venues = new HashMap<>();
    final Map<String, List<VenueLocation>> venueLocations = new HashMap<>();
    final List<Staff> judges = new ArrayList<>();
    final List<Staff> ringStaff = new ArrayList<>();
    final List<Staff> trainees = new ArrayList<>();

    /** Kritikker pr. "BUCKET|SEX" -> [race, tekst]. */
    final Map<String, List<String[]>> critiques = new HashMap<>();

    /** Alle hunde fra dogs.csv, i tilfældig (men deterministisk) rækkefølge. */
    final List<DogSeed> candidates = new ArrayList<>();
    /** Hunde der er gemt i databasen, i den rækkefølge de første gang blev brugt. */
    final List<DogSeed> usedDogs = new ArrayList<>();
    private final Set<String> usedRegNumbers = new HashSet<>();
    private final Map<String, Breeder> breeders = new HashMap<>();
    private final Map<Breeder, String> breederCountry = new HashMap<>();
    /** Opdrættere, der også ejer hunde ("EO" i kataloget), som AppUser. */
    private final Map<Breeder, AppUser> breederOwners = new HashMap<>();
    private final List<AppUser> owners = new ArrayList<>();
    private final Map<String, List<AppUser>> ownersByBreed = new HashMap<>();
    private final Set<String> usedEmails = new HashSet<>();
    private int syntheticRegCounter = 30000;
    /** Billeder til genererede hunde pr. dog.ceo-mappe (fra dog_image_pool.csv). Hentes første gang, de skal bruges. */
    private Map<String, Deque<String>> imagePool;
    /**
     * Racens dog.ceo-billede ("husky/xyz.jpg"). Bruges kun til at finde billedpuljen til
     * genererede hunde. Racens eget billede (Breed.imagePath) kommer fra koebhund.dk.
     */
    private final Map<String, String> dogCeoImageByBreed = new HashMap<>();

    int judgingCount;
    int ruleViolations;

    SeedRun(EntityManager em, SeedProperties props, String passwordHash) {
        this.em = em;
        this.props = props;
        this.random = new Random(props.getRandomSeed());
        this.passwordHash = passwordHash;
    }

    void run() {
        log.info("Seed: history-from={}, today={}, random-seed={}", props.getHistoryFrom(), props.getToday(), props.getRandomSeed());
        seedCountriesAndBreeds();
        seedOrganisationsAndVenues();
        seedStaff();
        loadCritiques();
        loadDogCandidates();

        ShowBuilder builder = new ShowBuilder(this);
        int shows = 0;
        for (Map<String, String> row : SeedCsv.read("shows.csv")) {
            if (builder.build(row)) shows++;
        }
        seedTestUsers(builder);
        log.info("Seed færdig: {} udstillinger, {} hunde, {} ejere, {} bedømmelser, {} regelbrud fundet af JudgingRules",
                shows, usedDogs.size(), owners.size(), judgingCount, ruleViolations);
    }

    // ------------------------------------------------------------------ reference

    private void seedCountriesAndBreeds() {
        new TreeMap<>(SeedNames.COUNTRY_NAMES).forEach((code, name) -> {
            Country c = new Country(code, name);
            em.persist(c);
            countries.put(code, c);
        });
        for (int i = 0; i < FCI_GROUP_NAMES.length; i++) {
            FCIGroup g = new FCIGroup();
            g.setFciGroupNumber(i + 1);
            g.setName(FCI_GROUP_NAMES[i]);
            em.persist(g);
            groups.put(i + 1, g);
        }
        for (Map<String, String> row : SeedCsv.read("breeds.csv")) {
            Breed b = new Breed();
            b.setName(row.get("name_da"));
            b.setEnglishName(row.get("name_en"));
            b.setFciNumber(row.get("fci_number"));
            b.setFciGroup(groups.get(Integer.parseInt(row.get("fci_group"))));
            b.setImagePath(blankToNull(row.get("koebhund_image")));
            b.setLink(blankToNull(row.get("koebhund_link")));
            b.setBreedDescription(blankToNull(row.get("description")));
            String dogCeoImage = blankToNull(row.get("image_path"));
            if (dogCeoImage != null) dogCeoImageByBreed.put(b.getName(), dogCeoImage);
            em.persist(b);
            breeds.put(b.getName(), b);
        }
    }

    private void seedOrganisationsAndVenues() {
        for (Map<String, String> row : SeedCsv.read("organisations.csv")) {
            Organisation o = new Organisation();
            o.setName(row.get("name"));
            o.setContact(blankToNull(row.get("contact")));
            o.setPhone(blankToNull(row.get("phone")));
            o.setLink(blankToNull(row.get("link")));
            if (!row.get("street").isBlank()) {
                o.setAddress(persistAddress(row.get("street"), row.get("house"), row.get("postal"), row.get("city"), "DK"));
            }
            em.persist(o);
            organisations.put(o.getName(), o);
        }
        for (Map<String, String> row : SeedCsv.read("venues.csv")) {
            Venue v = new Venue();
            v.setName(row.get("name"));
            v.setAddress(persistAddress(row.get("street"), row.get("house"), row.get("postal"), row.get("city"), "DK"));
            em.persist(v);
            venues.put(row.get("key"), v);
            List<VenueLocation> locations = new ArrayList<>();
            for (String name : row.get("locations").split("\\|")) {
                VenueLocation loc = new VenueLocation();
                loc.setName(name);
                loc.setVenue(v);
                em.persist(loc);
                locations.add(loc);
            }
            venueLocations.put(row.get("key"), locations);
        }
    }

    private void seedStaff() {
        for (Map<String, String> row : SeedCsv.read("judges.csv")) {
            Staff s = new Staff();
            s.setStaffName(row.get("name"));
            em.persist(s);
            judges.add(s);
        }
        for (int i = 0; i < 40; i++) {
            ringStaff.add(newStaff(SeedNames.fullName(random, "DK")));
        }
        for (int i = 0; i < 8; i++) {
            trainees.add(newStaff(SeedNames.fullName(random, "DK")));
        }
    }

    private Staff newStaff(String name) {
        Staff s = new Staff();
        s.setStaffName(name);
        s.setCountry(countries.get("DK"));
        em.persist(s);
        return s;
    }

    private void loadCritiques() {
        for (Map<String, String> row : SeedCsv.read("critiques.csv")) {
            critiques.computeIfAbsent(row.get("bucket") + "|" + row.get("sex"), k -> new ArrayList<>())
                    .add(new String[]{row.get("breed"), row.get("text")});
        }
    }

    private void loadDogCandidates() {
        for (Map<String, String> row : SeedCsv.read("dogs.csv")) {
            Breed breed = breeds.get(row.get("breed"));
            if (breed == null) continue;
            DogSeed d = new DogSeed();
            d.regNo = row.get("reg_no");
            d.name = row.get("name");
            d.breed = breed;
            d.birthDate = LocalDate.parse(row.get("birth_date"));
            d.sex = "M".equals(row.get("sex")) ? Sex.M : Sex.F;
            d.color = blankToNull(row.get("color"));
            d.champion = "1".equals(row.get("champion"));
            d.working = "1".equals(row.get("working"));
            d.regCountry = countries.containsKey(row.get("reg_country")) ? row.get("reg_country") : "DK";
            d.imagePath = blankToNull(row.get("image_path"));
            candidates.add(d);
            usedRegNumbers.add(d.regNo);
        }
        Collections.shuffle(candidates, random);
    }

    // ------------------------------------------------------------------ hunde

    /** Gemmer hunden (med reg.nr, opdrætter og ejer) første gang den bruges. */
    Dog ensurePersisted(DogSeed d) {
        if (d.entity != null) return d.entity;
        Dog dog = new Dog();
        dog.setName(d.name);
        dog.setBirthDate(d.birthDate);
        dog.setSex(d.sex);
        dog.setColor(d.color);
        dog.setBreed(d.breed);
        dog.setImagePath(d.imagePath);
        dog.setNickname(nicknameFor(d));
        Breeder breeder = breederFor(d);
        dog.setBreeder(breeder);
        em.persist(dog);

        DogRegistrationNumber reg = new DogRegistrationNumber();
        reg.setRegistrationNumber(d.regNo);
        reg.setCountry(countries.get(d.regCountry));
        reg.setCurrent(true);
        reg.setDog(dog);
        em.persist(reg);

        d.entity = dog;
        usedDogs.add(d);
        assignOwners(d, breeder);
        return dog;
    }

    /** Ny (opdigtet) hund af en given race, fx en hvalp eller en ekstra hund til en klubudstilling. */
    DogSeed syntheticDog(Breed breed, LocalDate birthDate, Sex sex) {
        DogSeed d = new DogSeed();
        DogSeed parentKennel = null;
        for (DogSeed c : candidates) {
            if (c.breed == breed && random.nextInt(3) == 0) {
                parentKennel = c;
                break;
            }
        }
        String callName = SeedNames.pick(random, SeedNames.PUPPY_NAMES);
        if (parentKennel != null) {
            Kennel k = kennelOf(parentKennel.name);
            d.name = k.prefix ? k.name + " " + callName : callName + " " + k.name;
            d.regCountry = parentKennel.regCountry.equals("SE") || parentKennel.regCountry.equals("NO")
                    ? parentKennel.regCountry : "DK";
        } else {
            d.name = SeedNames.pick(random, SeedNames.KENNEL_WORDS) + " " + callName;
            d.regCountry = "DK";
        }
        d.breed = breed;
        d.birthDate = birthDate;
        d.sex = sex;
        d.color = null;
        d.regNo = nextRegNo(d.regCountry, birthDate);
        d.imagePath = nextPoolImage(breed);
        if (!callName.contains(" ")) d.callName = callName; // "Lysgårdens Bella" kaldes Bella
        return d;
    }

    /**
     * Næste billede til en genereret hund af racen. Puljen findes via mappen i racens dog.ceo-billede
     * ("husky/xyz.jpg" -> "husky"). Billedet lægges bagerst igen, så puljen genbruges, når den er brugt op.
     * Racer uden dog.ceo-billede giver null.
     */
    private String nextPoolImage(Breed breed) {
        String breedImage = dogCeoImageByBreed.get(breed.getName());
        if (breedImage == null) return null;
        if (imagePool == null) {
            imagePool = new HashMap<>();
            for (Map<String, String> row : SeedCsv.read("dog_image_pool.csv")) {
                imagePool.computeIfAbsent(row.get("folder"), k -> new ArrayDeque<>()).add(row.get("image_path"));
            }
        }
        String folder = breedImage.substring(0, breedImage.indexOf('/'));
        Deque<String> pool = imagePool.get(folder);
        if (pool == null || pool.isEmpty()) return breedImage;
        String img = pool.pollFirst();
        pool.addLast(img);
        return img;
    }

    private String nextRegNo(String country, LocalDate birthDate) {
        String reg;
        do {
            syntheticRegCounter += 1 + random.nextInt(7);
            int year = birthDate.getYear() + (birthDate.getMonthValue() > 10 ? 1 : 0);
            reg = switch (country) {
                case "SE" -> "SE" + syntheticRegCounter + "/" + year;
                case "NO" -> "NO" + syntheticRegCounter + "/" + String.valueOf(year).substring(2);
                default -> "DK" + String.format(Locale.ROOT, "%05d", syntheticRegCounter % 100000) + "/" + year;
            };
        } while (!usedRegNumbers.add(reg));
        return reg;
    }

    private record Kennel(String name, boolean prefix) {}

    private static final Pattern SUFFIX = Pattern.compile(" (av|of|vom|von|van|de|du|des|from|at|z|ze|od) (.+)$", Pattern.CASE_INSENSITIVE);

    private static Kennel kennelOf(String dogName) {
        int s = dogName.indexOf("'s ");
        if (s < 0) s = dogName.indexOf("`s ");
        if (s > 0) return new Kennel(dogName.substring(0, s + 2), true);
        Matcher m = SUFFIX.matcher(dogName);
        if (m.find()) return new Kennel(m.group(1) + " " + m.group(2), false);
        int space = dogName.indexOf(' ');
        return new Kennel(space > 0 ? dogName.substring(0, space) : dogName, true);
    }

    private Breeder breederFor(DogSeed d) {
        String key = d.breed.getName() + "|" + kennelOf(d.name).name().toLowerCase(Locale.ROOT);
        return breeders.computeIfAbsent(key, k -> {
            Breeder b = new Breeder();
            String country = d.regCountry;
            b.setName(SeedNames.fullName(random, country));
            String[] a = SeedNames.address(random, country);
            b.setAddress(newAddress(a[0], a[1], a[2], a[3], a[4]));
            b.setPhone(SeedNames.phone(random));
            b.setLink(BREEDER_LINK);
            em.persist(b);
            breederCountry.put(b, country);
            return b;
        });
    }

    /**
     * Ca. 30 % ejes af opdrætteren selv ("EO" i kataloget). Ellers 1-3 hunde pr. ejer, gerne samme race.
     * 15 % af hundene har en medejer.
     */
    private void assignOwners(DogSeed d, Breeder breeder) {
        String breedKey = d.breed.getName();
        List<AppUser> sameBreed = ownersByBreed.computeIfAbsent(breedKey, k -> new ArrayList<>());
        AppUser owner = null;
        if (random.nextDouble() < 0.30) {
            owner = breederOwners.computeIfAbsent(breeder,
                    b -> newOwner(breederCountry.getOrDefault(b, "DK"), b.getName()));
        } else if (!sameBreed.isEmpty() && random.nextDouble() < 0.45) {
            AppUser candidate = sameBreed.get(random.nextInt(sameBreed.size()));
            if (candidate.getDogsIOwn().size() < 3) owner = candidate;
        }
        if (owner == null) {
            owner = newOwner(d.regCountry);
            sameBreed.add(owner);
        }
        owner.getDogsIOwn().add(d.entity);
        if (random.nextDouble() < 0.15) {
            AppUser coOwner = newOwner(d.regCountry);
            coOwner.getDogsIOwn().add(d.entity);
        }
    }

    private AppUser newOwner(String country) {
        return newOwner(country, null);
    }

    private AppUser newOwner(String country, String name) {
        String nationality = countries.containsKey(country) ? country : "DK";
        AppUser u = new AppUser();
        u.setName(name != null ? name : SeedNames.fullName(random, nationality));
        u.setNationality(countries.get(nationality));
        u.setRole(AppUserRole.hundeejer);
        u.setDogsIOwn(new HashSet<>());
        u.setDogsIFollow(new HashSet<>());
        if (random.nextDouble() < 0.20) {
            u.setEmail(uniqueEmail(u.getName()));
            u.setPasswordHash(passwordHash);
        }
        em.persist(u);
        owners.add(u);
        return u;
    }

    private String uniqueEmail(String name) {
        String base = SeedNames.emailSlug(name);
        String email = base + "@example.com";
        int n = 2;
        while (!usedEmails.add(email)) {
            email = base + n++ + "@example.com";
        }
        return email;
    }

    /** Faste testbrugere med kendt password (seed.dev-password). */
    private void seedTestUsers(ShowBuilder builder) {
        AppUser admin = new AppUser();
        admin.setName("DKK Admin");
        admin.setEmail("admin@dkk.test");
        admin.setPasswordHash(passwordHash);
        admin.setRole(AppUserRole.admin);
        admin.setNationality(countries.get("DK"));
        admin.setDogsIOwn(new HashSet<>());
        admin.setDogsIFollow(new HashSet<>());
        em.persist(admin);

        List<Dog> featured = builder.featuredDogs();
        AppUser owner = new AppUser();
        owner.setName("Test Hundeejer");
        owner.setEmail("ejer@dkk.test");
        owner.setPasswordHash(passwordHash);
        owner.setRole(AppUserRole.hundeejer);
        owner.setNationality(countries.get("DK"));
        owner.setDogsIOwn(new HashSet<>(featured.subList(0, Math.min(3, featured.size()))));
        owner.setDogsIFollow(new HashSet<>());
        em.persist(owner);

        AppUser follower = new AppUser();
        follower.setName("Test Følger");
        follower.setEmail("foelger@dkk.test");
        follower.setPasswordHash(passwordHash);
        follower.setRole(AppUserRole.bruger);
        follower.setNationality(countries.get("DK"));
        follower.setDogsIOwn(new HashSet<>());
        follower.setDogsIFollow(new HashSet<>(featured.subList(Math.min(3, featured.size()), Math.min(7, featured.size()))));
        em.persist(follower);

        // Nogle af de almindelige brugere med login følger også et par hunde
        for (AppUser u : owners) {
            if (u.getEmail() != null && random.nextDouble() < 0.3 && !usedDogs.isEmpty()) {
                int n = 1 + random.nextInt(4);
                for (int i = 0; i < n; i++) {
                    u.getDogsIFollow().add(usedDogs.get(random.nextInt(usedDogs.size())).entity);
                }
            }
        }
    }

    // ------------------------------------------------------------------ adresser

    private Address persistAddress(String street, String house, String postal, String city, String country) {
        Address a = newAddress(street, house, postal, city, country);
        em.persist(a);
        return a;
    }

    /** Ny (ikke-persisteret) adresse. Breeder kaskaderer selv; Venue/Organisation bruger persistAddress. */
    private Address newAddress(String street, String house, String postal, String city, String country) {
        PostalCode pc = postalCodes.computeIfAbsent(country + "|" + postal, k -> {
            PostalCode p = new PostalCode(countries.get(country), postal, city);
            em.persist(p);
            return p;
        });
        return new Address(street, house, null, null, pc);
    }

    // ------------------------------------------------------------------ hjælpere

    /** Klasse ud fra alder på bedømmelsesdagen. Samme hund lander stabilt i samme klasse (seedet på reg.nr). */
    static DogClass classFor(DogSeed d, LocalDate date) {
        long months = ChronoUnit.MONTHS.between(d.birthDate, date);
        Random own = new Random(d.regNo.hashCode() * 31L + date.getYear());
        DogClass c;
        if (months < 3) return null;
        else if (months < 6) c = DogClass.BABY;
        else if (months < 9) c = DogClass.HVALP;
        else if (months < 15) c = DogClass.JUNIOR;
        else if (months < 18) c = own.nextDouble() < 0.7 ? DogClass.JUNIOR : DogClass.MELLEM;
        else if (months < 24) c = d.champion ? DogClass.CHAMPION : own.nextDouble() < 0.6 ? DogClass.MELLEM : DogClass.AABEN;
        else if (months < 96) c = d.champion ? DogClass.CHAMPION : d.working ? DogClass.BRUGS : DogClass.AABEN;
        else c = own.nextDouble() < 0.75 ? DogClass.VETERAN : d.champion ? DogClass.CHAMPION : DogClass.AABEN;
        return c.acceptsAge((int) months) ? c : null;
    }

    /**
     * Kaldenavn til ca. 90 % af hundene. Bruger sin egen Random seedet på reg.nr., så den fælles
     * random-strøm (og dermed alle øvrige data) er uændret. Genererede hunde beholder deres kaldenavn fra
     * stamtavlenavnet; de øvrige får et navn, der passer til kønnet.
     */
    static String nicknameFor(DogSeed d) {
        Random own = new Random(d.regNo.hashCode() * 7919L + 17);
        if (own.nextDouble() >= NICKNAME_SHARE) return null;
        if (d.callName != null) return d.callName;
        String[] gendered = d.sex == Sex.M ? SeedNames.NICKNAMES_MALE : SeedNames.NICKNAMES_FEMALE;
        int total = gendered.length + SeedNames.NICKNAMES_UNISEX.length;
        int i = own.nextInt(total);
        return i < gendered.length ? gendered[i] : SeedNames.NICKNAMES_UNISEX[i - gendered.length];
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    /** Hund fra CSV eller genereret. entity sættes, når den gemmes. */
    static final class DogSeed {
        String regNo;
        String name;
        Breed breed;
        LocalDate birthDate;
        Sex sex;
        String color;
        boolean champion;
        boolean working;
        String regCountry;
        String imagePath;
        String callName;
        Dog entity;
    }
}
