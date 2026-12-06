package org.example.backend.controller;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.userService.AppUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/{userId}/follows/{dogId}")
    public ResponseEntity<Void> followDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.followDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/follows/{dogId}")
    public ResponseEntity<Void> unfollowDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.unfollowDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/follows")
    public List<FollowedDogDTO> getFollowedDogs(@PathVariable int userId) {
        return appUserService.getFollowedDogs(userId);
    }

}
