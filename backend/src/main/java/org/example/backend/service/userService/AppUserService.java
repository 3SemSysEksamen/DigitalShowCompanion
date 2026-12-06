package org.example.backend.service.userService;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;

import java.util.List;

public interface AppUserService {
    void followDog(int userId, int dogId);
    void unfollowDog(int userId, int dogId);
    List<FollowedDogDTO> getFollowedDogs(int userID);
}
