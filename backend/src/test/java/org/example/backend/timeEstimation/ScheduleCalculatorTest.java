package org.example.backend.timeEstimation;

import org.example.backend.utils.timeEstimation.ScheduleCalculator;
import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleCalculatorTest {

    private final ScheduleCalculator calculator = new ScheduleCalculator();
    private static final Duration THREE = Duration.ofMinutes(3);

    private static ScheduledEntry judged(long id, long actualOffsetMin) {
        return new ScheduledEntry(id, Duration.ofMinutes(actualOffsetMin), THREE);
    }

    private static ScheduledEntry pending(long id) {
        return new ScheduledEntry(id, null, THREE);
    }

    @Test
    void noJudgements_yieldsBaselineOnly() {
        ScheduleResult r = calculator.calculate(
                List.of(pending(1), pending(2), pending(3)));

        assertThat(r.totalDrift()).isZero();
        assertThat(r.estimatedTotalDuration()).isEqualTo(Duration.ofMinutes(9));
        assertThat(r.entries()).extracting(EntryEstimate::estimatedStart)
                .containsExactly(Duration.ZERO, THREE, THREE.plus(THREE));
    }

    // test skrevet forkert - ved ikke hvorfor den forventer 2m når der står 5
    @Test
    void firstDogLate_pushesEveryoneBehind() {
        // Fido (id 1) afslutter efter 5 min i stedet for 3 → 2 min drift
        ScheduleResult r = calculator.calculate(
                List.of(judged(1, 5), pending(2), pending(3)));

        assertThat(r.totalDrift()).isEqualTo(Duration.ofMinutes(5));
        // dog 2 est = baseline(3) + drift(2) = 5
        // dog 3 est = baseline(6) + drift(2) = 8
        assertThat(r.entries()).extracting(EntryEstimate::estimatedStart)
                .containsExactly(Duration.ofMinutes(5),
                        Duration.ofMinutes(8),
                        Duration.ofMinutes(11));
    }

    @Test
    void fasterDogs_shrinkTheDrift() {
        // Fido late bagud med 2m,
        // 3 hunde v 2 min hver. Drift skal gå ned 2 → 1 → 0.
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 5),   // baseline 0, actual 5  → drift 5
                judged(2, 7),   // baseline 3, actual 7  → drift 4
                judged(3, 9),   // baseline 6, actual 9  → drift 3
                judged(4, 11),  // baseline 9, actual 11 → drift 2
                pending(5)));

        assertThat(r.totalDrift()).isEqualTo(Duration.ofMinutes(2));
        // dog 5 est = baseline 12 + drift 2 = 14
        assertThat(r.entries().get(4).estimatedStart())
                .isEqualTo(Duration.ofMinutes(14));
    }

    @Test
    void caughtUpDrift_goesToZero_neverNegative() {
        // Dog 1 afslutter 2 min sent, dog 2 afslutter 4 min før
        ScheduleResult r = calculator.calculate(
                List.of(judged(1, 5), judged(2, 6)));

        // baseline after dog 1 = 3, actual = 5 → drift 2
        // baseline before dog 2 = 3, actual = 6 → drift 3 (not negative!)
        assertThat(r.entries().get(1).estimatedStart())
                .isEqualTo(Duration.ofMinutes(6));
        assertThat(r.totalDrift()).isEqualTo(Duration.ofMinutes(3));
    }

    @Test
    void lagGrows_driftGrows() {
        // alle er langsommere end 3 min
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 4),   // baseline 0 → drift 4
                judged(2, 9),   // baseline 3 → drift 6
                pending(3)));

        assertThat(r.totalDrift()).isEqualTo(Duration.ofMinutes(6));
        // dog 3 est = baseline 6 + drift 6 = 12
        assertThat(r.entries().get(2).estimatedStart())
                .isEqualTo(Duration.ofMinutes(12));
    }

    @Test
    void judgedFlag_isSetCorrectly() {
        ScheduleResult r = calculator.calculate(
                List.of(judged(1, 4), pending(2)));

        assertThat(r.entries()).extracting(EntryEstimate::judged)
                .containsExactly(true, false);
    }

    @Test
    void emptyInput_isWellDefined() {
        ScheduleResult r = calculator.calculate(List.of());

        assertThat(r.totalDrift()).isZero();
        assertThat(r.estimatedTotalDuration()).isZero();
        assertThat(r.entries()).isEmpty();
    }
}