package org.example.backend.seed;

import org.example.backend.model.Facility;
import org.example.backend.model.InfoPost;
import org.example.backend.model.ProgramItem;
import org.example.backend.model.enums.InfoPostCategory;
import org.example.backend.model.enums.ShowType;
import org.example.backend.model.enums.Type;
import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.ShowDay;
import org.example.backend.model.show.VenueLocation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Al "info om udstillingen": opslag, dagens program og faciliteter. */
class ShowInfoBuilder {

    // "mandag den 11. januar 2027"
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("EEEE 'den' d. MMMM yyyy", Locale.of("da"));

    private final SeedRun run;

    ShowInfoBuilder(SeedRun run) {
        this.run = run;
    }

    void build(DogShow show, List<ShowDay> days, String venueKey) {
        boolean dkk = show.getShowType() == ShowType.INTERNATIONAL_CACIB;
        for (ShowDay day : days) {
            addProgram(day, dkk);
            addFacilities(day, venueKey, dkk);
        }
        addInfoPosts(show, days.get(0), dkk);
    }

    // ---------- Dagens program ----------
    private void addProgram(ShowDay day, boolean dkk) {
        program(day, LocalTime.of(7, 45), "Indgangen åbner");
        program(day, LocalTime.of(9, 0), "Bedømmelse starter i alle ringe");
        if (dkk) {
            program(day, LocalTime.of(16, 0), "Konkurrencer i Store Ring");
        }
    }

    private void program(ShowDay day, LocalTime time, String title) {
        ProgramItem item = new ProgramItem();
        item.setStartTime(time);
        item.setTitle(title);
        item.setShowDay(day);
        run.em.persist(item);
    }

    // ---------- Opslag ----------
    private void addInfoPosts(DogShow show, ShowDay firstDay, boolean dkk) {
        LocalDate today = run.props.getToday();
        LocalDate announced = show.getStartDate().minusDays(60);
        if (announced.isAfter(today)) announced = today.minusDays(1);
        LocalDateTime published = announced.atTime(12, 0);
        String venue = show.getVenue().getName();
        boolean multiDay = !show.getStartDate().equals(show.getEndDate());

        // Om dagen
        info(firstDay, InfoPostCategory.GENERAL, "Velkommen til " + show.getName(),
                (dkk ? "En international udstilling med CACIB. " : "En national klubudstilling. ")
                        + (multiDay ? "Udstillingen strækker sig over flere dage, og racerne er fordelt på dagene. " : "")
                        + "Bedømmelserne foregår indendørs i " + venue + ".",
                published);
        if (dkk) {
            info(firstDay, InfoPostCategory.GENERAL, "Hund og Familie",
                    "Besøg Hund og Familie-standen med aktiviteter for hele familien. "
                            + "Her kan du hilse på hundene og få en snak om valg af hund og opdræt.",
                    published.plusDays(1));
        }

        // Besøg udstillingen
        info(firstDay, InfoPostCategory.VISIT, "Hunde og hvalpe",
                "Tilmeldte hunde får adgang ved at vise deres startnummer. "
                        + "Gæstehunde fra 12 uger kan købe adgang ved indgangen og skal have vaccinationspapirer med. "
                        + "Hvalpe under 12 uger har ikke adgang.",
                published);

        // Tilmelding (fristerne regnes ud fra startdatoen, ligesom hos DKK)
        LocalDate firstDeadline = show.getStartDate().minusDays(33);
        LocalDate secondDeadline = show.getStartDate().minusDays(26);
        info(firstDay, InfoPostCategory.ENTRY, "Tilmeldingsfrister",
                "1. frist: " + DATE.format(firstDeadline) + " kl. 23.59. "
                        + "2. frist: " + DATE.format(secondDeadline) + " kl. 08.00, kun online og med forhøjet gebyr. "
                        + "Dommerændringer efter fristen fremgår ikke af dommerlisten. Det er altid navnet på ringlisten, der gælder.",
                published);

        // Praktiske oplysninger
        info(firstDay, InfoPostCategory.PRACTICAL, "Parkering og ankomst",
                "Der er gratis parkering ved " + venue + ". Følg skiltningen til udstillerparkeringen, "
                        + "og hold din hund i snor på hele området.",
                published.plusDays(2));
        info(firstDay, InfoPostCategory.PRACTICAL, "Overnatning og autocampere",
                "Det er ikke tilladt at campere i telt. Autocampere må holde på parkeringspladsen natten over, "
                        + "men der er ingen strøm, bad eller toilet, og der må ikke stilles fortelte eller hvalpegårde op.",
                published.plusDays(2));
        info(firstDay, InfoPostCategory.PRACTICAL, "Deltagerinformation",
                "Deltagerinformation og startnummer sendes ca. 2 uger før udstillingen. Du kan også finde det under Min side.",
                published.plusDays(3));
        if (dkk) {
            info(firstDay, InfoPostCategory.PRACTICAL, "Katalog og resultater",
                    "Kataloget offentliggøres, når dørene åbner på første udstillingsdag. "
                            + "Resultaterne opdateres live, efterhånden som racerne er bedømt.",
                    published.plusDays(5));
        }
    }

    private void info(ShowDay day, InfoPostCategory category, String title, String body, LocalDateTime publishedAt) {
        InfoPost p = new InfoPost();
        p.setCategory(category);
        p.setTitle(title);
        p.setBody(body);
        p.setPublishedAt(publishedAt);
        p.setShowDay(day);
        run.em.persist(p);
    }

    // ---------- Faciliteter (flyttet fra ShowBuilder, uændret) ----------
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
}
