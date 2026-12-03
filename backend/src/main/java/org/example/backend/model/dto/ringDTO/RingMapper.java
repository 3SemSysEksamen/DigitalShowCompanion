package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.Judging;
import org.example.backend.model.dto.staff.JudgeDTO;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.Ring;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class RingMapper {

    /** Ud fra en Showing, henter vi et Entry, hvorfra vi henter en Dog, og udleder dets Judging
     * Derefter mapper vi dette på vores DTO -> disse fremgår i accordion view. **/
    public DogEntryDTO mapDogEntryDTO(DogShowing showing) {
        Entry entry = showing.getEntry();
        Dog dog = entry.getDog();
        Judging judging = showing.getJudging();

        List<String> awards = judging == null ? List.of()
                : judging.getAwards().stream()
                .map(a -> a.getAwardType().name())
                .toList();

        return new DogEntryDTO(
                dog.getId(),
                dog.getName(),
                entry.getCatalogueNumber(),
                judging != null && judging.getGrade() != null ? judging.getGrade().name() : null,
                awards,
                judging != null ? judging.getClassPlacement() : null,
                judging != null && judging.isHasCk(),
                judging != null ? judging.getSexPlacement() : null,
                judging != null ? judging.getCritique() : null,
                judging != null ? judging.getJudgedAt() : null,
                showing.getPlannedEntrance(),
                showing.getActualEntrance()
        );
    }

    /** Vi gemmer den første tilgængelige tid fra vores fremvisninger i klasserne..
     * Klasserne bliver sorteret efter katalognr. **/
    public ClassViewDTO mapClassViewDTO(DogClass dogClass, Sex sex, List<DogShowing> showings) {
        LocalTime plannedStart = showings.get(0).getJudgingBlock().getPlannedStart();
        List<DogEntryDTO> dogs = showings.stream()
                .map(this::mapDogEntryDTO)
                .sorted(Comparator.comparing(
                        d -> d.catalogueNumber() == null ? Integer.MAX_VALUE : d.catalogueNumber()))
                .toList();
        return new ClassViewDTO(dogClass.name(), plannedStart, sex, dogs);
    }

    /** Grupperet efter køn + race.
     * LinkedHashMap beholder rækkefølgen disse er indsat i db -> skal undersøges.**/
    public BreedListViewDTO mapBreedListViewDTO(Breed breed, List<DogShowing> showings) {
        Map<Sex, List<DogShowing>> bySex = showings.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getEntry().getDog().getSex(),
                        LinkedHashMap::new, Collectors.toList()));

        List<ClassViewDTO> classes = new ArrayList<>();
        for (var sexEntry : bySex.entrySet()) {
            Map<DogClass, List<DogShowing>> byClass = sexEntry.getValue().stream()
                    .collect(Collectors.groupingBy(
                            s -> s.getJudgingBlock().getDogClass(),
                            () -> new TreeMap<>(), // lambda expression til at bruge enums egen rækkefølge -> rækkefølge de bedømmes i
                            Collectors.toList()));
            for (var classEntry : byClass.entrySet()) {
                classes.add(mapClassViewDTO(
                        classEntry.getKey(), sexEntry.getKey(), classEntry.getValue()));
            }
        }
        return new BreedListViewDTO(breed.getName(), classes);
    }

    /** Til sidst samles de.
     * Dommer gemmes som sin egen DTO -> til genanvendelighed.
     * Vi mapper de racer som er i ringen -> først finder vi showings for den dag.
     * Disse populater vores BreedListDTO,
     * Denne populater ClassViewDTO,
     * som populater DogEntryDTO...
     * Til sidst streamer vi til den første starttid. Denne gemmes i RingOverviewDTO.**/
    public RingOverviewDTO mapRingOverviewDTO(
            Ring ring, List<DogShowing> showings, List<JudgeDTO> judges) {

        Map<Breed, List<DogShowing>> byBreed = showings.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getJudgingBlock().getBreed(),
                        LinkedHashMap::new, Collectors.toList()));

        List<BreedListViewDTO> breeds = byBreed.entrySet().stream()
                .map(e -> mapBreedListViewDTO(e.getKey(), e.getValue()))
                .toList();

        LocalTime ringStart = showings.stream()
                .map(s -> s.getJudgingBlock().getPlannedStart())
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new RingOverviewDTO(
                ring.getRingName(),
                ring.getLocation(),
                judges,
                ringStart,
                breeds
        );
    }
}
