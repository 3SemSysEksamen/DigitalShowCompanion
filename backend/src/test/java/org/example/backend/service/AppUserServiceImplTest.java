package org.example.backend.service;

import org.example.backend.exceptions.AppUserNotFoundException;
import org.example.backend.model.AppUser;
import org.example.backend.model.dto.followDTO.FollowedDogMapper;
import org.example.backend.model.dto.followDTO.FollowedRingDTO;
import org.example.backend.model.dto.followDTO.FollowedRingMapper;
import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.example.backend.service.dogService.DogService;
import org.example.backend.service.showService.RingService;
import org.example.backend.service.userService.AppUserServiceImpl;
import org.example.backend.service.timeEstimationService.TimeEstimationService;
import org.example.backend.model.dto.myPageDTO.MyPageMapper;
import org.example.backend.utils.TodayProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppUserServiceImplTest {

    @Mock AppUserRepository appUserRepository;
    @Mock DogService dogService;
    @Mock FollowedDogMapper followedDogMapper;
    @Mock RingService ringService;
    @Spy FollowedRingMapper followedRingMapper = new FollowedRingMapper();
    @Mock TodayProvider todayProvider;
    @Mock TimeEstimationService timeEstimationService;
    @Mock MyPageMapper myPageMapper;
    @InjectMocks AppUserServiceImpl appUserService;

    @Test
    void unknownEmail_throwsAppUserNotFound() {
        when(appUserRepository.findByEmail("ukendt@dkk.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appUserService.followRing("ukendt@dkk.test", 1))
                .isInstanceOf(AppUserNotFoundException.class);
        verifyNoInteractions(ringService);
    }

    @Test
    void getFollowedRings_returnsRingsFromAllDaysSortedByDate() {
        // Tidligere kom kun ringe fra én hardcodet dato (5.12.2026) med
        Ring december = ring(1, "Ring 1", LocalDate.of(2026, 12, 5));
        Ring november = ring(2, "Ring 4", LocalDate.of(2026, 11, 7));
        AppUser user = new AppUser();
        user.setRingsIFollow(Set.of(december, november));
        when(appUserRepository.findByEmail("foelger@dkk.test")).thenReturn(Optional.of(user));

        assertThat(appUserService.getFollowedRings("foelger@dkk.test"))
                .extracting(FollowedRingDTO::id)
                .containsExactly(2, 1);
    }

    private static Ring ring(int id, String name, LocalDate date) {
        ShowDay day = new ShowDay();
        day.setShowDate(date);
        Ring ring = new Ring();
        ring.setId(id);
        ring.setRingName(name);
        ring.setShowDay(day);
        return ring;
    }
}
