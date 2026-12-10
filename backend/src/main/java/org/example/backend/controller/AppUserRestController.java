package org.example.backend.controller;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.userService.AppUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/{userId}")
@CrossOrigin("*")
public class AppUserRestController {

    private final AppUserService appUserService;
    private final AppUserRepository appUserRepository;

    public AppUserRestController(AppUserService appUserService, AppUserRepository appUserRepository) {
        this.appUserService = appUserService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/dog-follow/{dogId}")
    public ResponseEntity<Void> followDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.followDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/dog-follow/{dogId}")
    public ResponseEntity<Void> unfollowDog(@PathVariable int userId, @PathVariable int dogId) {
        appUserService.unfollowDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dog-follow")
    public List<FollowedDogDTO> getFollowedDogs(@PathVariable int userId) {
        return appUserService.getFollowedDogs(userId);
    }

    @PostMapping("/ring-follow/{ringId}")
    public ResponseEntity<Void> followRing(@PathVariable int userId, @PathVariable int ringId){
        appUserService.followRing(userId, ringId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/ring-follow/{ringId}")
    public ResponseEntity<Void> unfollowRing(@PathVariable int userId, @PathVariable int ringId){
        appUserService.unfollowRing(userId, ringId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ring-follow")
    public List<FollowedRingDTO> getFollowedRings(@PathVariable int userId) {
        return appUserService.getFollowedRings(userId);
    }


}
