package org.example.backend.service.userService;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;

import java.util.List;

public interface AppUserService {
    void followDog(int userId, int dogId);
    void unfollowDog(int userId, int dogId);
    List<FollowedDogDTO> getFollowedDogs(int userID);
    void followRing(int userId, int ringId);
    void unfollowRing(int userId, int ringId);
    List<FollowedRingDTO> getFollowedRings(int userId);
}
