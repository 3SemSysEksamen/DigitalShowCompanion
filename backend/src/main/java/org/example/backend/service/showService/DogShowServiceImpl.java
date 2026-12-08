package org.example.backend.service.showService;


import org.example.backend.exceptions.ShowNotFoundException;
import org.example.backend.model.dto.showDTO.DogShowMapper;
import org.example.backend.model.dto.showDTO.DogShowDTO;
import org.example.backend.model.show.DogShow;
import org.example.backend.repository.DogShowRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DogShowServiceImpl implements DogShowService {

    private final DogShowRepository dogShowRepository;
    private final DogShowMapper dogShowMapper;

    public DogShowServiceImpl(DogShowRepository dogShowRepository, DogShowMapper dogShowMapper) {
        this.dogShowRepository = dogShowRepository;
        this.dogShowMapper = dogShowMapper;
    }

    @Override
    public List<DogShowDTO> findAllShows() {
        return dogShowRepository.findAllByOrderByStartDateAsc()
                .stream()
                .map(dogShowMapper::toDogShowDTO)
                .toList();

    }

    @Override
    public DogShow findOrThrow(int id) {
        return dogShowRepository.findById(id)
                .orElseThrow(() -> new ShowNotFoundException("Udstilling med id " + id + " findes ikke"));
    }
}
