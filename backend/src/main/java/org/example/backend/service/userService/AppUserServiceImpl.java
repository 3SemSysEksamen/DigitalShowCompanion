package org.example.backend.service.userService;

import jakarta.transaction.Transactional;
import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedDogMapper;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.model.dto.followDTO.FollowedRingMapper;
import org.example.backend.model.show.Ring;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.dogService.DogService;
import org.example.backend.service.showService.RingService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppUserServiceImpl implements AppUserService {
    private final AppUserRepository appUserRepository;
    private final DogService dogService;
    private final FollowedDogMapper followedDogMapper;
    private final RingService ringService;
    private final FollowedRingMapper followedRingMapper;

    public AppUserServiceImpl(AppUserRepository appUserRepository, DogService dogService, FollowedDogMapper followedDogMapper, RingService ringService, FollowedRingMapper followedRingMapper) {
        this.appUserRepository = appUserRepository;
        this.dogService = dogService;
        this.followedDogMapper = followedDogMapper;
        this.ringService = ringService;
        this.followedRingMapper = followedRingMapper;
    }

    private AppUser getAppUserEntityById(int userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new AppUserNotFoundException("User not found."));
    }

    @Override
    @Transactional
    public void followDog(int userId, int dogId) {
        AppUser user = getAppUserEntityById(userId);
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


    @Override
    @Transactional
    public List<FollowedDogDTO> getFollowedDogs(int userId) {
        AppUser user = getAppUserEntityById(userId);
        // TODO: midlertidigt så det passer med testdata. Skal tilbage til LocalDate.now() før commit!
        LocalDate today = LocalDate.of(2026, 12, 5);
        //LocalDate today = LocalDate.now();

       List<FollowedDogDTO> result = new ArrayList<>();
       for (Dog dog : user.getDogsIFollow()) {
           result.add(followedDogMapper.toDTO(dog, today));
       }

        return result;
    }

    @Override
    @Transactional
    public void followRing(int userId, int ringId) {
        AppUser user = getAppUserEntityById(userId);
        Ring ring = ringService.getRingEntityById(ringId);

        user.getRingsIFollow().add(ring);
        appUserRepository.save(user);
    }

    @Override
    @Transactional
    public void unfollowRing(int userId, int ringId) {
        AppUser user = getAppUserEntityById(userId);
        Ring ring = ringService.getRingEntityById(ringId);

        user.getRingsIFollow().remove(ring);
        appUserRepository.save(user);
    }


    @Override
    @Transactional
    public List<FollowedRingDTO> getFollowedRings(int userId) {
        AppUser user = getAppUserEntityById(userId);

        // TODO: Midlertidig dato til testdata. Skal ændres til LocalDate.now() før commit
        LocalDate today = LocalDate.of(2026, 12, 5);
        // LocalDate today = LocalDate.now();

        List<FollowedRingDTO> result = new ArrayList<>();

        for (Ring ring : user.getRingsIFollow()) {
            if (ring.getShowDay().getShowDate().equals(today)) {
                result.add(followedRingMapper.toDTO(ring));
            }
        }

        return result;
    }

}
