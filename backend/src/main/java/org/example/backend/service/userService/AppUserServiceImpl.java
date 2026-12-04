package org.example.backend.service.userService;

import jakarta.transaction.Transactional;
import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.Dog;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.dogService.DogService;
import org.springframework.stereotype.Service;

@Service
public class AppUserServiceImpl implements AppUserService {
    private final AppUserRepository appUserRepository;
    private final DogService dogService;

    public AppUserServiceImpl(AppUserRepository appUserRepository, DogService dogService) {
        this.appUserRepository = appUserRepository;
        this.dogService = dogService;
    }

    @Override
    @Transactional
    public void followDog(int userId, int dogId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new AppUserNotFoundException("user not found"));

        Dog dog = dogService.getDogEntityById(dogId);

        user.getDogsIFollow().add(dog);
        appUserRepository.save(user);
    }

    @Override
    @Transactional
    public void unfollowDog(int userId, int dogId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new AppUserNotFoundException("user not found"));

        Dog dog = dogService.getDogEntityById(dogId);

        user.getDogsIFollow().remove(dog);
        appUserRepository.save(user);
    }
}
