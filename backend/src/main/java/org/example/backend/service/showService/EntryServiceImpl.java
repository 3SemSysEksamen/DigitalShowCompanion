package org.example.backend.service.showService;

import org.example.backend.model.dto.ringDTO.ClassViewDTO;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.EntryRepository;
import org.example.backend.service.dogService.DogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EntryServiceImpl implements EntryService {
    private final EntryRepository entryRepository;
    private final DogService dogService;
    private final ShowDayService showDayService;
    private final RingService ringService;

    public EntryServiceImpl(EntryRepository entryRepository,
                            DogService dogService,
                            ShowDayService showDayService,
                            RingService ringService) {
        this.entryRepository = entryRepository;
        this.dogService = dogService;
        this.showDayService = showDayService;
        this.ringService = ringService;
    }

//    public List<ClassViewDTO> ClassViewDTOByBreedIdAndShowDayId(int breedId, int showDayId) {
//        List<Entry> entries = findByBreedIdAndShowDayId(breedId, showDayId);
//
//
//    }

    @Override
    public List<Entry> findByBreedIdAndShowDayId(int breedId, int showDayId) {
        return entryRepository.findByShowDay_Id(showDayId)
                .stream()
                .filter(entry -> entry.getDog() != null
                        && entry.getDog().getBreed() != null
                        && entry.getDog().getBreed().getId() == breedId)
                .toList();

    }





}
