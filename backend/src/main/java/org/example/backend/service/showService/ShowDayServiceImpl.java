package org.example.backend.service.showService;

import org.example.backend.exceptions.ShowDayNotFoundException;
import org.example.backend.model.dto.showDTO.ShowDayHeaderDTO;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.ShowDayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowDayServiceImpl implements ShowDayService {

    private final ShowDayRepository showDayRepository;

    public ShowDayServiceImpl(ShowDayRepository showDayRepository) {
        this.showDayRepository = showDayRepository;
    }

    @Override
    public ShowDay findShowDayById(int showDayId) {

        return showDayRepository.findById(showDayId)
                .orElseThrow(() -> new ShowDayNotFoundException(showDayId));
    }

    @Override
    public List<ShowDay> findByDogShowId(int dogShowId) {
        return showDayRepository.findByDogShow_Id(dogShowId);
    }

    @Override
    @Transactional(readOnly = true)
    public ShowDayHeaderDTO getShowDayHeader(int showDayId) {
        ShowDay showDay = findShowDayById(showDayId);
        return new ShowDayHeaderDTO(
                showDay.getId(),
                showDay.getDogShow().getId(),
                showDay.getDogShow().getName(),
                showDay.getShowDate()
        );
    }
}