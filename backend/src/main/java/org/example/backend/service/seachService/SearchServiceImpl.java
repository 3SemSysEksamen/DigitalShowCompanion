package org.example.backend.service.seachService;


import org.example.backend.model.Breed;
import org.example.backend.model.dto.searchDTO.SearchResultDTO;
import org.example.backend.repository.DogShowRepository;
import org.example.backend.repository.EntryRepository;
import org.example.backend.repository.RingRepository;
import org.example.backend.repository.ShowDayRepository;
import org.example.backend.repository.dogRepository.BreedRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;



@Service
public class SearchServiceImpl implements SearchService {

    private static final int MIN_LENGTH = 2;

    private final BreedRepository breedRepository;
    private final RingRepository ringRepository;
    private final EntryRepository entryRepository;
    private final DogShowRepository dogShowRepository;
    private final ShowDayRepository showDayRepository;

    public SearchServiceImpl(BreedRepository breedRepository,
                             RingRepository ringRepository,
                             EntryRepository entryRepository, DogShowRepository dogShowRepository, ShowDayRepository showDayRepository) {
        this.breedRepository = breedRepository;
        this.ringRepository = ringRepository;
        this.entryRepository = entryRepository;
        this.dogShowRepository = dogShowRepository;
        this.showDayRepository = showDayRepository;
    }

    @Override
    public List<SearchResultDTO> search(Integer showDayId, String query) {
        if (query == null || query.trim().length() < MIN_LENGTH) {
            return new ArrayList<>();
        }
        String q = query.trim();

        if (showDayId != null) {
            return searchShowDay(showDayId, q);
        }
        return searchGlobal(q);
    }

    private List<SearchResultDTO> searchGlobal(String q) {
        List<SearchResultDTO> results = new ArrayList<>();
        LocalDate today = LocalDate.now();

        dogShowRepository.findTop5ByNameContainingIgnoreCaseOrderByStartDateDesc(q).forEach(show ->
                results.add(new SearchResultDTO(
                        "SHOW",
                        show.getId(),
                        show.getName() + " (" + show.getStartDate() + ")",
                        "#/show/" + show.getId())));

        for (Breed breed : breedRepository.findTop5ByNameContainingIgnoreCase(q)) {
            showDayRepository.findUpcomingShowDaysForBreed(breed.getId(), today).stream()
                    .findFirst()
                    .ifPresent(day -> results.add(new SearchResultDTO(
                            "BREED",
                            breed.getId(),
                            breed.getName() + " (næste: " + day.getShowDate() + ")",
                            "#/showday/" + day.getId() + "/breed/" + breed.getId())));
        }

        return results;
    }

    private List<SearchResultDTO> searchShowDay(int showDayId, String q) {
        List<SearchResultDTO> results = new ArrayList<>();

        breedRepository.searchGroupsOnShowDay(showDayId, q).forEach(group ->
                results.add(new SearchResultDTO(
                        "GROUP",
                        group.getId(),
                        "Gruppe " + group.getFciGroupNumber() + ": " + group.getName(),
                        "#/showday/" + showDayId + "/groups")));

        breedRepository.searchBreedsOnShowDay(showDayId, q).stream()
                .limit(5)
                .forEach(breed -> results.add(new SearchResultDTO(
                        "BREED",
                        breed.getId(),
                        breed.getName(),
                        "#/showday/" + showDayId + "/breed/" + breed.getId())));

        ringRepository.findTop5ByShowDay_IdAndRingNameContainingIgnoreCase(showDayId, q).forEach(ring ->
                results.add(new SearchResultDTO(
                        "RING",
                        ring.getId(),
                        ring.getRingName(),
                        "#/showday/" + showDayId + "/ring/" + ring.getId())));

        entryRepository.findTop10ByShowDay_IdAndDog_NameContainingIgnoreCase(showDayId, q).forEach(entry ->
                results.add(new SearchResultDTO(
                        "DOG",
                        entry.getDog().getId(),
                        entry.getDog().getName(),
                        "#/showday/" + showDayId + "/dog/" + entry.getDog().getId())));

        return results;
    }
}

