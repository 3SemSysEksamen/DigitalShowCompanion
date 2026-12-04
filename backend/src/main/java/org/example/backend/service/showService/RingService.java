package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.RingOverviewDTO;

public interface RingService {
    RingOverviewDTO getRingOverview(int ringId);
}