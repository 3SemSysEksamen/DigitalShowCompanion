package org.example.backend.service.showService;

import jakarta.transaction.Transactional;
import org.example.backend.model.dto.showDTO.RingViewDTO;
import org.example.backend.model.dto.showDTO.RingViewMapper;
import org.example.backend.model.show.ShowDay;
import org.springframework.stereotype.Service;

@Service
public class RingServiceImpl implements RingService {

    private final ShowDayService showDayService;
    private final RingViewMapper ringViewMapper;

    public RingServiceImpl(
            ShowDayService showDayService,
            RingViewMapper ringViewMapper) {

        this.showDayService = showDayService;
        this.ringViewMapper = ringViewMapper;
    }

    @Override
    @Transactional
    public RingViewDTO findRingViewByShowDayId(int showDayId) {

        ShowDay foundShowDay = showDayService.findShowDayById(showDayId);

        return ringViewMapper.showDayToRingViewDTO(foundShowDay);
    }
}
