package org.example.backend.controller;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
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
    private final AppUserRepository appUserRepository;

    public AppUserController(AppUserService appUserService, AppUserRepository appUserRepository) {
        this.appUserService = appUserService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/{userId}/dog-follows/{dogId}")
    public ResponseEntity<Void> followDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.followDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/dog-follows/{dogId}")
    public ResponseEntity<Void> unfollowDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.unfollowDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/dog-follows")
    public List<FollowedDogDTO> getFollowedDogs(@PathVariable int userId) {
        return appUserService.getFollowedDogs(userId);
    }

    @PostMapping("/{userId}/ring-follows/{ringId}")
    public ResponseEntity<Void> followRing(@PathVariable int userId, @PathVariable int ringId){
        appUserService.followRing(userId, ringId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/ring-follows/{ringId}")
    public ResponseEntity<Void> unfollowRing(@PathVariable int userId, @PathVariable int ringId){
        appUserService.unfollowRing(userId, ringId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/ring-follows")
    public List<FollowedRingDTO> getFollowedRings(@PathVariable int userId) {
        return appUserService.getFollowedRings(userId);
    }

}
