package org.example.backend.utils.timeEstimation.dto;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Hvor en hund står i køen i sin ring, udledt af tidsestimatorens resultat (#165).
 *
 * @param currentEntryId tilmeldingen, der bedømmes nu (første ikke-bedømte i ringens rækkefølge)
 * @param dogsAhead      antal ikke-bedømte hunde før hunden i ringens rækkefølge
 * @param estimatedWait  forventet ventetid fra den nuværende hund til hunden (aldrig negativ)
 * @param estimatedStart forventet klokkeslæt for hundens tur (ringstart + estimatorens estimatedStart)
 */
public record QueuePosition(
        long currentEntryId,
        int dogsAhead,
        Duration estimatedWait,
        LocalTime estimatedStart
) {

    /**
     * Finder hundens plads i køen.
     * <p>
     * Ventetiden regnes fra den hund, der bedømmes nu, og ikke fra uret. Appens "i dag"
     * kommer fra TodayProvider og er ikke nødvendigvis den rigtige dato, så forskellen
     * mellem to estimater er det eneste tal, der passer sammen med resten af estimatoren.
     *
     * @param ordered   estimatorens tilmeldinger i ringens rækkefølge
     * @param entryId   hundens tilmelding
     * @param ringStart ringens planlagte start (til at gøre offset om til et klokkeslæt)
     * @return tom, hvis hunden ikke står i ringen eller allerede er bedømt
     */
    public static Optional<QueuePosition> of(List<EntryEstimate> ordered, long entryId, LocalTime ringStart) {
        EntryEstimate current = null;
        int dogsAhead = 0;

        for (EntryEstimate estimate : ordered) {
            if (estimate.judged()) {
                continue;
            }
            if (current == null) {
                current = estimate;
            }
            if (estimate.entryId() == entryId) {
                Duration wait = estimate.estimatedStart().minus(current.estimatedStart());
                return Optional.of(new QueuePosition(
                        current.entryId(),
                        dogsAhead,
                        wait.isNegative() ? Duration.ZERO : wait,
                        ringStart.plus(estimate.estimatedStart())));
            }
            dogsAhead++;
        }
        return Optional.empty();
    }
}
