package org.example.backend.model.dto.entryDTO;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.breederDTO.BreederMapper;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingMapper;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupMapper;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;
import org.example.backend.model.dto.judgingDTO.JudgingMapper;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class EntryMapper {

    private final DogFCIGroupMapper fciGroupMapper;
    private final BreederMapper breederMapper;
    private final JudgingMapper judgingMapper;
    private final DogShowingMapper dogShowingMapper;

    @Value("${app.images.base-url:}")
    private String imageBaseUrl;

    @Value("${breed.images.base-url:}")
    private String breedImageBaseUrl;

    public EntryMapper(DogFCIGroupMapper fciGroupMapper, BreederMapper breederMapper,
                       JudgingMapper judgingMapper, DogShowingMapper dogShowingMapper) {
        this.fciGroupMapper = fciGroupMapper;
        this.breederMapper = breederMapper;
        this.judgingMapper = judgingMapper;
        this.dogShowingMapper = dogShowingMapper;
    }



    private static final Comparator<EntryDogDTO> BY_CATALOGUE_NUMBER =
            Comparator.comparing(EntryDogDTO::catalogueNumber,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    private record ClassKey(DogClass dogClass, Sex sex) {}

    //Hanner før tæver og derefter ENUM klasse bedømmelsesrækkefølge
    private static final Comparator<ClassKey> JUDGING_ORDER  =
            Comparator.comparing(ClassKey::sex)
                    .thenComparing(ClassKey::dogClass);

    public EntryBreedDTO toEntryBreedDTO(Breed breed, List<Entry> entries) {

        // 1) Flad liste -> sorteret map: (klasse, køn) -> entries
        Map<ClassKey, List<Entry>> entriesByClass = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> new ClassKey(e.getDogClass(), e.getDog().getSex()),
                        () -> new TreeMap<>(JUDGING_ORDER),   // sorteret map i stedet for HashMap
                        Collectors.toList()));

        // 2) Hver gruppe -> EntryClassDTO med sine hunde
        List<EntryClassDTO> classes = entriesByClass.entrySet().stream()
                .map(group -> new EntryClassDTO(
                        group.getKey().dogClass().name(),
                        group.getKey().sex(),
                        group.getValue().stream()
                                .map(this::toEntryDogDTO)
                                .sorted(BY_CATALOGUE_NUMBER)
                                .toList()))
                .toList();

        String breedImageUrl = breed.getImagePath() != null ? breedImageBaseUrl + breed.getImagePath() : null;
        return new EntryBreedDTO(breed.getName(), breedImageUrl, breed.getBreedDescription(), breed.getLink(), classes);
    }

    private EntryDogDTO toEntryDogDTO(Entry entry) {
        Dog dog = entry.getDog();

        // Kun DENNE tilmeldings showings, ikke hundens samlede historik.
        // Ring og planlagt tid kommer med for alle showings, også bedømte. Ellers
        // mister racesiden ring, tid og dommere, så snart racen er bedømt (#148).
        List<JudgingDTO> judgings = new ArrayList<>();
        List<DogShowingDTO> showings = new ArrayList<>();
        for (DogShowing showing : entry.getDogShowings()) {
            if (showing.getJudging() != null) {
                judgings.add(judgingMapper.toDTO(showing.getJudging()));
            }
            showings.add(dogShowingMapper.DogShowingToDto(showing));
        }

        return new EntryDogDTO(
                dog.getId(),
                entry.getId(),
                entry.getCatalogueNumber(),
                dog.getName(),
                dog.getNickname(),
                dog.getBirthDate(),
                dog.getSex().toString(),
                dog.getColor(),
                imageUrl(dog.getImagePath()),
                dog.getBreed().getName(),
                entry.getDogClass().name(),
                fciGroupMapper.dogFCIGroupToDTO(dog.getBreed().getFciGroup()),
                breederMapper.breederToDTO(dog.getBreeder()),
                judgings,
                showings
        );
    }

    private String imageUrl(String path) {
        return path != null ? imageBaseUrl + path : null;
    }
}
