package org.example.backend.service.timeEstimationService;

import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.QueuePosition;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public interface TimeEstimationService {
    Duration findDelayForRing(int ringId);
    List<EntryEstimate> findEntryEstimates(int ringId);
    // tom, hvis ringen ikke har en plan, eller hunden allerede er bedømt
    Optional<QueuePosition> findQueuePosition(int ringId, long entryId);
}
