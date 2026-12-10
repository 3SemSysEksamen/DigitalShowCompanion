package org.example.backend.service;

import org.example.backend.model.show.Ring;
import org.example.backend.service.showService.RingService;
import org.example.backend.service.timeEstimationService.TimeEstimationServiceImpl;
import org.example.backend.utils.timeEstimation.RingScheduleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeEstimationServiceImplTest {

    @Mock RingService ringService;
    @Mock RingScheduleMapper ringScheduleMapper;
    @InjectMocks TimeEstimationServiceImpl timeEstimationService;

    @Test
    void ringWithoutSchedule_returnsEmptyListNotNull() {
        // null blev til en tom HTTP-body, som frontendens response.json() fejler på
        Ring ring = mock(Ring.class);
        when(ring.getJudgingBlocks()).thenReturn(List.of());
        when(ringService.getRingEntityById(3)).thenReturn(ring);
        when(ringScheduleMapper.calculateForRing(any(), any())).thenReturn(Optional.empty());

        assertThat(timeEstimationService.findEntryEstimates(3)).isEmpty();
    }
}
