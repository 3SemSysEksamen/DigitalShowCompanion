package org.example.backend.service.timeEstimationService;

import org.example.backend.utils.timeEstimation.dto.EntryEstimate;

import java.time.Duration;
import java.util.List;

public interface TimeEstimationService {
    Duration findDelayForRing(int ringId);
    List<EntryEstimate> findEntryEstimates(int ringId);
}
