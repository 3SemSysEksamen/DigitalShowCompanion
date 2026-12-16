package org.example.backend.service.timeEstimationService;

import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.service.showService.RingService;
import org.example.backend.utils.timeEstimation.RingScheduleMapper;
import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.QueuePosition;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TimeEstimationServiceImpl  implements TimeEstimationService{
    private final RingService ringService;
    private final RingScheduleMapper ringScheduleMapper;

    public TimeEstimationServiceImpl(RingService ringService, RingScheduleMapper ringScheduleMapper) {
        this.ringService = ringService;
        this.ringScheduleMapper = ringScheduleMapper;
    }


    @Transactional(readOnly = true)
    public Optional<ScheduleResult> calculateSchedule(int ringId){
        return calculateSchedule(ringService.getRingEntityById(ringId));
    }

    private Optional<ScheduleResult> calculateSchedule(Ring ring){
        List<DogShowing> dogShowingList = new ArrayList<>();
        for(JudgingBlock judgingBlock: ring.getJudgingBlocks()){
            dogShowingList.addAll(judgingBlock.getDogShowingList());
        }
        return ringScheduleMapper.calculateForRing(ring, dogShowingList);
    }

    @Override
    @Transactional(readOnly = true)
    public Duration findDelayForRing(int ringId) {
        return calculateSchedule(ringId)
                .map(ScheduleResult::totalDrift)
                .orElse(Duration.ZERO);
    }

    @Transactional
    public List<EntryEstimate> findEntryEstimates(int ringId){
        Optional<ScheduleResult> delay = calculateSchedule(ringId);
        return delay.map(ScheduleResult::entries).orElse(List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QueuePosition> findQueuePosition(int ringId, long entryId) {
        Ring ring = ringService.getRingEntityById(ringId);
        Optional<LocalDateTime> ringStart = ringScheduleMapper.ringStart(ring);
        if (ringStart.isEmpty()) {
            return Optional.empty();
        }
        return calculateSchedule(ring).flatMap(schedule ->
                QueuePosition.of(schedule.entries(), entryId, ringStart.get().toLocalTime()));
    }

}
