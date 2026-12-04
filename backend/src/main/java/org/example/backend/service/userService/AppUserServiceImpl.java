package org.example.backend.service.userService;

import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.exceptions.DogNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.Dog;
import org.example.backend.repository.dogRepository.DogRepository;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class AppUserServiceImpl implements AppUserService {
    private final AppUserRepository appUserRepository;
    private final DogRepository dogRepository;

    public AppUserServiceImpl(AppUserRepository appUserRepository, DogRepository dogRepository) {
        this.appUserRepository = appUserRepository;
        this.dogRepository = dogRepository;
    }

@Override
    public void followDog(int userId, int dogId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new AppUserNotFoundException("user not found"));

        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new DogNotFoundException("Dog not found"));

        user.getDogsIFollow().add(dog);
        appUserRepository.save(user);
    }
}
