package org.example.backend.service.showService;

import org.example.backend.model.dto.dogShow.DogShowDTO;

import java.util.List;

public interface DogShowService {
    List<DogShowDTO> findAllShows();
}
