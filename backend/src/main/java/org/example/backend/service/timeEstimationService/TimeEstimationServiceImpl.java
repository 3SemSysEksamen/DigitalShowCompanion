package org.example.backend.service.timeEstimationService;

import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.service.showService.RingService;
import org.example.backend.utils.timeEstimation.RingScheduleMapper;
import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.springframework.stereotype.Service;


import java.time.Duration;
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


    private Optional<ScheduleResult> calculateSchedule(int ringId){
        Ring ring = ringService.getRingEntityById(ringId);
        List<DogShowing> dogShowingList = new ArrayList<>();
        for(JudgingBlock judgingBlock: ring.getJudgingBlocks()){
            dogShowingList.addAll(judgingBlock.getDogShowingList());
        }
        return ringScheduleMapper.calculateForRing(ring, dogShowingList);
    }

    public Duration findDelayForRing(int ringId){
        Optional<ScheduleResult> delay = calculateSchedule(ringId);
        return delay.map(ScheduleResult::totalDrift).orElse(Duration.ZERO);
    }

    public List<EntryEstimate> findEntryEstimates(int ringId){
        Optional<ScheduleResult> delay = calculateSchedule(ringId);
        return delay.map(ScheduleResult::entries).orElse(List.of());
    }

}
