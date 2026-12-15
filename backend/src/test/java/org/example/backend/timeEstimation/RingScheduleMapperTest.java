package org.example.backend.timeEstimation;

import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.example.backend.utils.timeEstimation.RingScheduleMapper;
import org.example.backend.utils.timeEstimation.ScheduleCalculator;
import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RingScheduleMapperTest {

    // Fast varighed pr. hund, så kun offset'et fra judgedAt betyder noget
    private final RingScheduleMapper mapper =
            new RingScheduleMapper(new ScheduleCalculator(), entry -> Duration.ofMinutes(3));

    @Test
    void judgedAtInUtcIsComparedWithLocalRingStartInCopenhagenTime() {
        // Ringen starter kl. 10:00 dansk tid den 5/12 (vintertid, UTC+1)
        ShowDay day = new ShowDay();
        day.setShowDate(LocalDate.of(2026, 12, 5));
        Ring ring = new Ring();
        ring.setShowDay(day);
        JudgingBlock block = new JudgingBlock();
        block.setRing(ring);
        block.setSortOrder(1);
        block.setPlannedStart(LocalTime.of(10, 0));
        ring.getJudgingBlocks().add(block);

        Entry entry = new Entry();
        entry.setId(1);
        entry.setCatalogueNumber(1);
        DogShowing showing = new DogShowing();
        showing.setEntry(entry);
        showing.setJudgingBlock(block);
        showing.setPlannedEntrance(LocalTime.of(10, 0));

        // Bedømt kl. 10:17 dansk tid = 09:17 UTC, og ingen actualEntrance
        Judging judging = new Judging();
        judging.setJudgedAt(Instant.parse("2026-12-05T09:17:00Z"));
        showing.setJudging(judging);

        ScheduleResult result = mapper.calculateForRing(ring, List.of(showing)).orElseThrow();
        EntryEstimate estimate = result.entries().getFirst();

        // 17 min efter ringstart, ikke 77 min (UTC læst som lokal) eller -43 min
        assertThat(estimate.judged()).isTrue();
        assertThat(estimate.estimatedStart()).isEqualTo(Duration.ofMinutes(17));
        assertThat(result.totalDrift()).isEqualTo(Duration.ofMinutes(17));
    }
}
