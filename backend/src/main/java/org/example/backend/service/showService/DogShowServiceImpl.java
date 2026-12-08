package org.example.backend.service.showService;


import org.example.backend.model.dto.dogShow.DogShowMapper;
import org.example.backend.model.dto.dogShow.DogShowDTO;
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
                .map(dogShowMapper::toSummaryDTO)
                .toList();

    }
}
