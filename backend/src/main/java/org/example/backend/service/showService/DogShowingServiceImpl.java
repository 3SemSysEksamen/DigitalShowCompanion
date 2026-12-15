package org.example.backend.service.showService;

import org.example.backend.exceptions.DogShowingNotFoundException;
import org.example.backend.model.show.DogShowing;
import org.example.backend.repository.DogShowingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DogShowingServiceImpl implements DogShowingService {
    private final DogShowingRepository dogShowingRepository;

    public DogShowingServiceImpl(DogShowingRepository dogShowingRepository) {
        this.dogShowingRepository = dogShowingRepository;
    }

    @Override
    public DogShowing findOrThrow(int dogShowingId) {
        return dogShowingRepository.findById(dogShowingId)
                .orElseThrow(() -> new DogShowingNotFoundException(dogShowingId));
    }

    @Override
    public List<DogShowing> findByEntryId(int entryId) {
        return dogShowingRepository.findByEntry_Id(entryId);
    }
}
