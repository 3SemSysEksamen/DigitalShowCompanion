package org.example.backend.service.showService;

import org.example.backend.model.dto.showDTO.ShowDayHeaderDTO;
import org.example.backend.model.show.ShowDay;

import java.util.List;

public interface ShowDayService {

    ShowDay findShowDayById(int showDayId);
    List<ShowDay> findByDogShowId(int dogShowId);
    ShowDayHeaderDTO getShowDayHeader(int showDayId);
}
