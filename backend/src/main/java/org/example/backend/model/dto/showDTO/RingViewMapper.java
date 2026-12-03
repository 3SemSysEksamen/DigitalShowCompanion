
package org.example.backend.model.dto.showDTO;

import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RingViewMapper {

    private final RingMapper ringMapper;

    public RingViewMapper(RingMapper ringMapper) {
        this.ringMapper = ringMapper;
    }

    public RingViewDTO showDayToRingViewDTO(ShowDay showDay) {

        List<RingDTO> ringDTOs = new ArrayList<>();

        for (Ring ring : showDay.getRings()) {
            ringDTOs.add(ringMapper.ringToDTO(ring));
        }

        return new RingViewDTO(
                showDay.getId(),
                showDay.getShowDate(),
                ringDTOs
        );
    }
}
