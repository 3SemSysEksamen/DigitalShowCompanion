package org.example.backend.service.showService;

import org.example.backend.model.dto.showDTO.DogShowMapper;
import org.example.backend.model.dto.showDTO.ShowDetailsDTO;
import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.ShowDay;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowPageServiceImpl implements ShowPageService {

    // Orkestrator: ejer intet repository, kun services (regel 3)
    private final DogShowService dogShowService;
    private final ShowDayService showDayService;
    private final DogShowMapper dogShowMapper;

    public ShowPageServiceImpl(DogShowService dogShowService, ShowDayService showDayService,
                               DogShowMapper dogShowMapper) {
        this.dogShowService = dogShowService;
        this.showDayService = showDayService;
        this.dogShowMapper = dogShowMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ShowDetailsDTO getShowPage(int showId) {
        DogShow show = dogShowService.findOrThrow(showId);
        List<ShowDay> days = showDayService.findByDogShowId(showId);
        return dogShowMapper.toDetailsDTO(show, days);
    }
}
