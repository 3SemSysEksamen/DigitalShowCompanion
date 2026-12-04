package org.example.backend.controller;

import org.example.backend.service.userService.AppUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/{userId}/follows/{dogId}")
    public ResponseEntity<Void> followDog(@PathVariable int userId, @RequestParam int dogId) {
        appUserService.followDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/unfollows/{dogId}")
    public ResponseEntity<Void> unfollowDog(@PathVariable int userId, @RequestParam int dogId) {
        appUserService.followDog(userId, dogId);
        return ResponseEntity.noContent().build();
    }

}
