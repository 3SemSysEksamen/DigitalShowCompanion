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

    private static Duration min(long minutes) {
        return Duration.ofMinutes(minutes);
    }

    /** Dog planned at plannedMin (minutes after ring start) that actually entered at actualMin. */
    private static ScheduledEntry judged(long id, long plannedMin, long actualMin) {
        return new ScheduledEntry(id, min(plannedMin), min(actualMin), THREE);
    }

    /** Dog planned at plannedMin that hasn't entered yet (or is absent). */
    private static ScheduledEntry pending(long id, long plannedMin) {
        return new ScheduledEntry(id, min(plannedMin), null, THREE);
    }

    @Test
    void noJudgements_yieldsPlanOnly() {
        ScheduleResult r = calculator.calculate(
                List.of(pending(1, 0), pending(2, 3), pending(3, 6)));

        assertThat(r.totalDrift()).isZero();
        assertThat(r.estimatedTotalDuration()).isEqualTo(min(9));
        assertThat(r.entries()).extracting(EntryEstimate::estimatedStart)
                .containsExactly(min(0), min(3), min(6));
    }

    @Test
    void firstDogLate_pushesEveryoneBehind() {
        // Dog 1 was planned at minute 0 but entered at minute 5 → 5 min late
        ScheduleResult r = calculator.calculate(
                List.of(judged(1, 0, 5), pending(2, 3), pending(3, 6)));

        assertThat(r.totalDrift()).isEqualTo(min(5));
        // dog 1 est = actual (5)
        // dog 2 est = planned 3 + drift 5 = 8
        // dog 3 est = planned 6 + drift 5 = 11
        assertThat(r.entries()).extracting(EntryEstimate::estimatedStart)
                .containsExactly(min(5), min(8), min(11));
        // plan ends at 9, plus the 5 min drift
        assertThat(r.estimatedTotalDuration()).isEqualTo(min(14));
    }

    @Test
    void fasterDogs_shrinkTheDrift() {
        // Each dog takes 2 min instead of the planned 3, so the drift shrinks by 1 per dog
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 5),    // drift 5
                judged(2, 3, 7),    // drift 4
                judged(3, 6, 9),    // drift 3
                judged(4, 9, 11),   // drift 2
                pending(5, 12)));

        assertThat(r.totalDrift()).isEqualTo(min(2));
        // dog 5 est = planned 12 + drift 2 = 14
        assertThat(r.entries().get(4).estimatedStart()).isEqualTo(min(14));
    }

    @Test
    void caughtUp_driftGoesToZero() {
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 2),    // 2 min late
                judged(2, 3, 3),    // back on time
                pending(3, 6)));

        assertThat(r.totalDrift()).isZero();
        assertThat(r.entries().get(2).estimatedStart()).isEqualTo(min(6));
    }

    @Test
    void aheadOfSchedule_givesNegativeDrift() {
        // Negative drift is intentional: the frontend shows it as "ahead" (green)
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 0),
                judged(2, 3, 1),    // 2 min early
                pending(3, 6)));

        assertThat(r.totalDrift()).isEqualTo(min(-2));
        assertThat(r.entries().get(2).estimatedStart()).isEqualTo(min(4));
    }

    @Test
    void lagGrows_driftGrows() {
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 4),    // drift 4
                judged(2, 3, 9),    // drift 6
                pending(3, 6)));

        assertThat(r.totalDrift()).isEqualTo(min(6));
        // dog 3 est = planned 6 + drift 6 = 12
        assertThat(r.entries().get(2).estimatedStart()).isEqualTo(min(12));
    }

    @Test
    void plannedGapsBetweenBlocks_areNotCountedAsDelay() {
        // Regression: the plan has a 2 min break (BIK) before dog 3, so it's planned at 8, not 6.
        // Everyone is exactly on time, so there must be no drift.
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 0),
                judged(2, 3, 3),
                pending(3, 8)));

        assertThat(r.totalDrift()).isZero();
        assertThat(r.entries()).extracting(EntryEstimate::baselineStart)
                .containsExactly(min(0), min(3), min(8));
        assertThat(r.entries().get(2).estimatedStart()).isEqualTo(min(8));
    }

    @Test
    void unjudgedDogInTheMiddle_doesNotChangeDrift() {
        // Dog 2 is absent ("ikke mødt"): no actual time, so the drift carries over from dog 1
        ScheduleResult r = calculator.calculate(List.of(
                judged(1, 0, 2),
                pending(2, 3),
                judged(3, 6, 8)));

        assertThat(r.totalDrift()).isEqualTo(min(2));
        assertThat(r.entries().get(1).estimatedStart()).isEqualTo(min(5));
    }

    @Test
    void judgedFlag_isSetCorrectly() {
        ScheduleResult r = calculator.calculate(
                List.of(judged(1, 0, 4), pending(2, 3)));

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