package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.RingOverviewDTO;
import org.example.backend.model.dto.showDTO.RingViewDTO;

public interface RingService {

    RingViewDTO findRingViewByShowDayId(int showDayId);
    RingOverviewDTO getRingOverview(int ringId);
}