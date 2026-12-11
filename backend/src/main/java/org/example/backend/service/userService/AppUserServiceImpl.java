package org.example.backend.service.userService;

import jakarta.transaction.Transactional;
import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedDogMapper;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.model.dto.followDTO.FollowedRingMapper;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.Ring;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.dogService.DogService;
import org.example.backend.service.showService.RingService;
import org.example.backend.utils.TodayProvider;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AppUserServiceImpl implements AppUserService {
    private final AppUserRepository appUserRepository;
    private final DogService dogService;
    private final FollowedDogMapper followedDogMapper;
    private final RingService ringService;
    private final FollowedRingMapper followedRingMapper;
    private final TodayProvider todayProvider;

    public AppUserServiceImpl(AppUserRepository appUserRepository, DogService dogService, FollowedDogMapper followedDogMapper,
                              RingService ringService, FollowedRingMapper followedRingMapper, TodayProvider todayProvider) {
        this.appUserRepository = appUserRepository;
        this.dogService = dogService;
        this.followedDogMapper = followedDogMapper;
        this.ringService = ringService;
        this.followedRingMapper = followedRingMapper;
        this.todayProvider = todayProvider;
    }

    private AppUser getAppUserEntityByEmail(String email) {
        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new AppUserNotFoundException(email));
    }

    @Override
    @Transactional
    public void followDog(String email, int dogId) {
        AppUser user = getAppUserEntityByEmail(email);
        Dog dog = dogService.getDogEntityById(dogId);

        user.getDogsIFollow().add(dog);
        appUserRepository.save(user);
    }

    @Override
    @Transactional
    public void unfollowDog(String email, int dogId) {
        AppUser user = getAppUserEntityByEmail(email);
        Dog dog = dogService.getDogEntityById(dogId);

        user.getDogsIFollow().remove(dog);
        appUserRepository.save(user);
    }


    @Override
    @Transactional
    public List<FollowedDogDTO> getFollowedDogs(String email) {
        AppUser user = getAppUserEntityByEmail(email);
        LocalDate today = todayProvider.today();

        List<FollowedDogDTO> result = new ArrayList<>();
        for (Dog dog : user.getDogsIFollow()) {

            // NYT: servicen beslutter hvilken tilmelding der er relevant
            Entry currentEntry = findCurrentEntry(dog, today);


            // Kortet linker til kommende udstilling, ellers seneste
            Entry linkEntry = currentEntry;
            if (linkEntry == null) {
                linkEntry = findLatestEntry(dog);
            }

            Integer showDayId = null;
            if (linkEntry != null) {
                showDayId = linkEntry.getShowDay().getId();
            }

            result.add(followedDogMapper.toDTO(dog, currentEntry, showDayId));
        }
        return result;
    }


    //dagens eller næste tilmelding (null hvis ingen)
    private Entry findCurrentEntry(Dog dog, LocalDate today) {
        Entry currentEntry = null;
        for (Entry entry : dog.getEntryList()) {
            LocalDate date = entry.getShowDay().getShowDate();
            boolean notOver = !date.isBefore(today);
            boolean earlierThanCurrentEntry = currentEntry == null || date.isBefore(currentEntry.getShowDay().getShowDate());
            if (notOver && earlierThanCurrentEntry) {
                currentEntry = entry;
            }
        }
        return currentEntry;
    }

    // hundens seneste tilmelding uanset dato (null hvis ingen)
    private Entry findLatestEntry(Dog dog) {
        Entry latestEntry = null;
        for (Entry entry : dog.getEntryList()) {
            LocalDate date = entry.getShowDay().getShowDate();
            if (latestEntry == null || date.isAfter(latestEntry.getShowDay().getShowDate())) {
                latestEntry = entry;
            }
        }
        return latestEntry;
    }

    @Override
    @Transactional
    public void followRing(String email, int ringId) {
        AppUser user = getAppUserEntityByEmail(email);
        Ring ring = ringService.getRingEntityById(ringId);

        user.getRingsIFollow().add(ring);
        appUserRepository.save(user);
    }

    @Override
    @Transactional
    public void unfollowRing(String email, int ringId) {
        AppUser user = getAppUserEntityByEmail(email);
        Ring ring = ringService.getRingEntityById(ringId);

        user.getRingsIFollow().remove(ring);
        appUserRepository.save(user);
    }


    @Override
    @Transactional
    public List<FollowedRingDTO> getFollowedRings(String email) {
        AppUser user = getAppUserEntityByEmail(email);

        // Alle fulgte ringe, uanset dato. Ringoversigten bruger listen til at markere
        // de fulgte ringe på den dag, man kigger på, så den må ikke filtreres her.
        return user.getRingsIFollow().stream()
                .sorted(Comparator.comparing((Ring r) -> r.getShowDay().getShowDate())
                        .thenComparing(Ring::getRingName))
                .map(followedRingMapper::toDTO)
                .toList();
    }

}
