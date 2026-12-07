package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.RingDetailsDTO;
import org.example.backend.model.dto.ringDTO.RingListDTO;

public interface RingService {

    RingListDTO getRingList(int showDayId);
    RingDetailsDTO getRingDetails(int ringId);
}