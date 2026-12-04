
package org.example.backend.model.dto.showDTO;

import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RingViewMapper {

    private final RingListMapper ringListMapper;

    public RingViewMapper(RingListMapper ringListMapper) {
        this.ringListMapper = ringListMapper;
    }

    public RingViewDTO showDayToRingViewDTO(ShowDay showDay) {

        List<RingDTO> ringDTOs = new ArrayList<>();

        for (Ring ring : showDay.getRings()) {
            ringDTOs.add(ringListMapper.ringToDTO(ring));
        }

        return new RingViewDTO(
                showDay.getId(),
                showDay.getShowDate(),
                ringDTOs
        );
    }
}
