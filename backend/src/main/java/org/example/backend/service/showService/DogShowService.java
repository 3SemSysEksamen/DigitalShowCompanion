package org.example.backend.service.showService;

import org.example.backend.model.dto.ShowDTO.DogShowDTO;
import org.example.backend.model.dto.ShowDTO.ShowDetailsDTO;
import org.example.backend.model.show.DogShow;

import java.util.List;

public interface DogShowService {
    List<DogShowDTO> findAllShows();
    DogShow findOrThrow(int id);
}
