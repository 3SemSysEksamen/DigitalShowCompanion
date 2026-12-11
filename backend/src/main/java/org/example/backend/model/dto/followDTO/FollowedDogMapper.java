package org.example.backend.model.dto.followDTO;


import org.example.backend.model.Award;
import org.example.backend.model.Dog;
import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FollowedDogMapper {

    @Value("${app.images.base-url:}")
    private String imageBaseUrl;

    public FollowedDogDTO toDTO(Dog dog, Entry currentEntry, Integer showDayId) {
        String imageUrl = null;
        if (dog.getImagePath() != null) {
            imageUrl = imageBaseUrl + dog.getImagePath();
        }

        FollowedDogEntryDTO entryDTO = null;
        if (currentEntry != null) {
            entryDTO = entryToDTO(currentEntry);
        }

        return new FollowedDogDTO(
                dog.getId(),
                dog.getName(),
                dog.getNickname(),
                dog.getSex().name(),
                imageUrl,
                dog.getBreed().getName(),
                entryDTO,
                showDayId
        );
    }


    private FollowedDogEntryDTO entryToDTO(Entry entry) {
        String ringName = null;
        boolean judged = false;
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
