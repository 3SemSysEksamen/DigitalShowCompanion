package org.example.backend.controller;

import org.example.backend.repository.userRepository.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@CrossOrigin("*")
public class AppUserController {

    private final AppUserRepository appUserRepository;

    public AppUserController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

@PostMapping("/{dogId}/follow")
    public ResponseEntity<Void> follow(@PathVariable int dogId, @RequestParam int userId) {
        appUserRepository.follow(userId, dogId);
        return ResponseEntity.noContent().build();
    }

}
