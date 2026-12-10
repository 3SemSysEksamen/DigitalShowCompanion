package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.RingDetailsDTO;
import org.example.backend.model.dto.ringDTO.RingListDTO;
import org.example.backend.model.show.Ring;

public interface RingService {

    RingListDTO getRingList(int showDayId);
    RingDetailsDTO getRingDetails(int ringId);
    Ring getRingEntityById(int ringId);

}