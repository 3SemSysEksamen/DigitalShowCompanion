package org.example.backend.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.QueuePosition;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QueuePositionTest {

    private static final LocalTime RING_START = LocalTime.of(9, 0);

    private static EntryEstimate estimate(long id, long startMin, boolean judged) {
        Duration start = Duration.ofMinutes(startMin);
        return new EntryEstimate(id, start, start, judged, Duration.ofMinutes(3));
    }

    @Test
    void countsUnjudgedDogsAheadAndWaitsFromCurrentDog() {
        // 1 og 2 er bedømt, 3 er i ringen nu, 4 venter, 5 er vores hund
        List<EntryEstimate> ring = List.of(
                estimate(1, 0, true), estimate(2, 3, true),
                estimate(3, 7, false), estimate(4, 10, false), estimate(5, 13, false));

        QueuePosition position = QueuePosition.of(ring, 5, RING_START).orElseThrow();

        assertThat(position.currentEntryId()).isEqualTo(3);
        assertThat(position.dogsAhead()).isEqualTo(2);
        assertThat(position.estimatedWait()).isEqualTo(Duration.ofMinutes(6));
        assertThat(position.estimatedStart()).isEqualTo(LocalTime.of(9, 13));
    }

    @Test
    void judgedOrUnknownDog_hasNoPosition() {
        List<EntryEstimate> ring = List.of(estimate(1, 0, true), estimate(2, 3, false));

        assertThat(QueuePosition.of(ring, 1, RING_START)).isEmpty();
        assertThat(QueuePosition.of(ring, 99, RING_START)).isEmpty();
    }
}
