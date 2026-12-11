package org.example.backend.model.dto.followDTO;


public record FollowedDogDTO (
        int id,
        String name,
        String nickname,
        String sex,
        String imageUrl,
        String breed,
        FollowedDogEntryDTO entry,
        Integer showDayId
) {}
