package org.example.backend.model.dto.followDTO;


import org.example.backend.model.Award;
import org.example.backend.model.Dog;
import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class FollowedDogMapper {

    @Value("${app.images.base-url:}")
    private String imageBaseUrl;

    public FollowedDogDTO toDTO(Dog dog, LocalDate today) {
        String imageUrl = null;
        if (dog.getImagePath() != null) {
            imageUrl = imageBaseUrl + dog.getImagePath();
        }

        FollowedDogEntryDTO entryDTO = null;
        Entry entry = findCurrentEntry(dog, today);
        if ( entry != null) {
            entryDTO = entryToDTO(entry);
        }

        return new FollowedDogDTO(
                dog.getId(),
                dog.getName(),
                dog.getNickname(),
                dog.getSex().name(),
                imageUrl,
                dog.getBreed().getName(),
                entryDTO
        );
    }

    private Entry findCurrentEntry(Dog dog, LocalDate today) {
        Entry currentEntry = null;
        for (Entry entry : dog.getEntryList()) {
            LocalDate date = entry.getShowDay().getShowDate();
            boolean notOver = !date.isBefore(today);
            boolean earlierThanCurrentEntry = currentEntry == null || date.isBefore(currentEntry.getShowDay().getShowDate());
            if (notOver && earlierThanCurrentEntry) {
                currentEntry = entry;
            }
        }
        return currentEntry;
    }

    private FollowedDogEntryDTO entryToDTO(Entry entry) {
        String ringName = null;
        Boolean judged = false;
        List<String> awards = new ArrayList<>();

        for (DogShowing showing : entry.getDogShowings()) {
            ringName = showing.getJudgingBlock().getRing().getRingName();

            Judging judging = showing.getJudging();
            if(judging != null) {
                judged = true;
                for (Award award : judging.getAwards()) {
                    awards.add(award.getAwardType().name());
                }
            }
        }

        return new FollowedDogEntryDTO(
                entry.getShowDay().getShowDate(),
                entry.getCatalogueNumber(),
                entry.getDogClass().name(),
                ringName,
                judged,
                awards
        );
    }
}
