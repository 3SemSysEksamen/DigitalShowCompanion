package org.example.backend.controller;

import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.service.userService.AppUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
// "me" = den bruger, der er logget ind. Brugeren findes ud fra JWT'en (Principal),
// så man kan kun følge og se sine egne hunde og ringe.
@RequestMapping("/api/user/me")
@CrossOrigin("*")
public class AppUserRestController {

    private final AppUserService appUserService;

    public AppUserRestController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/dog-follow/{dogId}")
    public ResponseEntity<Void> followDog(Principal principal, @PathVariable int dogId) {
        appUserService.followDog(principal.getName(), dogId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/dog-follow/{dogId}")
    public ResponseEntity<Void> unfollowDog(Principal principal, @PathVariable int dogId) {
        appUserService.unfollowDog(principal.getName(), dogId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dog-follow")
    public List<FollowedDogDTO> getFollowedDogs(Principal principal) {
        return appUserService.getFollowedDogs(principal.getName());
    }

    @PostMapping("/ring-follow/{ringId}")
    public ResponseEntity<Void> followRing(Principal principal, @PathVariable int ringId){
        appUserService.followRing(principal.getName(), ringId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/ring-follow/{ringId}")
    public ResponseEntity<Void> unfollowRing(Principal principal, @PathVariable int ringId){
        appUserService.unfollowRing(principal.getName(), ringId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ring-follow")
    public List<FollowedRingDTO> getFollowedRings(Principal principal) {
        return appUserService.getFollowedRings(principal.getName());
    }


}
