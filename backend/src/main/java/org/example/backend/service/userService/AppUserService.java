package org.example.backend.service.userService;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;

import java.util.List;

public interface AppUserService {
    // email = den bruger, der er logget ind (fra JWT'en), ikke et id fra frontenden
    void followDog(String email, int dogId);
    void unfollowDog(String email, int dogId);
    List<FollowedDogDTO> getFollowedDogs(String email);
    void followRing(String email, int ringId);
    void unfollowRing(String email, int ringId);
    List<FollowedRingDTO> getFollowedRings(String email);
}
