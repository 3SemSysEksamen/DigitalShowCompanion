package org.example.backend.service.userService;

import jakarta.transaction.Transactional;
import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.followDTO.FollowedDogDTO;
import org.example.backend.model.dto.followDTO.FollowedDogMapper;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.model.dto.followDTO.FollowedRingMapper;
import org.example.backend.model.dto.myPageDTO.DogHistoryDTO;
import org.example.backend.model.dto.myPageDTO.MyPageMapper;
import org.example.backend.model.dto.myPageDTO.TodayDogDTO;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.dogService.DogService;
import org.example.backend.service.showService.RingService;
import org.example.backend.service.timeEstimationService.TimeEstimationService;
import org.example.backend.utils.TodayProvider;
import org.example.backend.utils.timeEstimation.dto.QueuePosition;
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
    private final TimeEstimationService timeEstimationService;
    private final MyPageMapper myPageMapper;

    public AppUserServiceImpl(AppUserRepository appUserRepository, DogService dogService, FollowedDogMapper followedDogMapper,
                              RingService ringService, FollowedRingMapper followedRingMapper, TodayProvider todayProvider,
                              TimeEstimationService timeEstimationService, MyPageMapper myPageMapper) {
        this.appUserRepository = appUserRepository;
        this.dogService = dogService;
        this.followedDogMapper = followedDogMapper;
        this.ringService = ringService;
        this.followedRingMapper = followedRingMapper;
        this.todayProvider = todayProvider;
        this.timeEstimationService = timeEstimationService;
        this.myPageMapper = myPageMapper;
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

    @Override
    @Transactional
    public List<TodayDogDTO> getToday(String email) {
        AppUser user = getAppUserEntityByEmail(email);
        LocalDate today = todayProvider.today();

        List<TodayDogDTO> result = new ArrayList<>();
        for (Dog dog : user.getDogsIFollow()) {
            for (Entry entry : dog.getEntryList()) {
                if (entry.getShowDay().getShowDate().equals(today)) {
                    result.add(toTodayDTO(entry));
                }
            }
        }
        // Først hundene, der venter (den næste øverst), derefter de bedømte
        result.sort(Comparator.comparing(TodayDogDTO::judged)
                .thenComparing(TodayDogDTO::estimatedStart, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(TodayDogDTO::dogName));
        return result;
    }

    private TodayDogDTO toTodayDTO(Entry entry) {
        DogShowing showing = findTodaysShowing(entry);
        if (showing == null || showing.getJudging() != null) {
            return myPageMapper.toTodayDTO(entry, showing, null, null);
        }
        // Køen (hunde foran, ventetid) kommer fra tidsestimatoren, så tallene passer med ringsiden
        Ring ring = showing.getJudgingBlock().getRing();
        QueuePosition position = timeEstimationService.findQueuePosition(ring.getId(), entry.getId()).orElse(null);
        Entry current = position != null ? findEntryInRing(ring, position.currentEntryId()) : null;
        return myPageMapper.toTodayDTO(entry, showing, position, current);
    }

    // Første ikke-bedømte visning i ringens rækkefølge, ellers den sidste (som så viser resultatet)
    private DogShowing findTodaysShowing(Entry entry) {
        List<DogShowing> showings = entry.getDogShowings().stream()
                .filter(s -> s.getJudgingBlock() != null)
                .sorted(Comparator.comparingInt((DogShowing s) -> s.getJudgingBlock().getSortOrder()))
                .toList();
        for (DogShowing showing : showings) {
            if (showing.getJudging() == null) {
                return showing;
            }
        }
        return showings.isEmpty() ? null : showings.getLast();
    }

    private Entry findEntryInRing(Ring ring, long entryId) {
        for (JudgingBlock block : ring.getJudgingBlocks()) {
            for (DogShowing showing : block.getDogShowingList()) {
                if (showing.getEntry().getId() == entryId) {
                    return showing.getEntry();
                }
            }
        }
        return null;
    }

    @Override
    @Transactional
    public List<DogHistoryDTO> getHistory(String email) {
        AppUser user = getAppUserEntityByEmail(email);
        LocalDate today = todayProvider.today();

        return user.getDogsIFollow().stream()
                .sorted(Comparator.comparing(Dog::getName))
                .map(dog -> myPageMapper.toHistoryDTO(dog, findJudgedShowingsBefore(dog, today)))
                .toList();
    }

    // Bedømte visninger fra dage før i dag, nyeste først
    private List<DogShowing> findJudgedShowingsBefore(Dog dog, LocalDate today) {
        return dog.getEntryList().stream()
                .filter(entry -> entry.getShowDay().getShowDate().isBefore(today))
                .flatMap(entry -> entry.getDogShowings().stream())
                .filter(showing -> showing.getJudging() != null)
                .sorted(Comparator.comparing((DogShowing s) -> s.getEntry().getShowDay().getShowDate()).reversed())
                .toList();
    }

}
