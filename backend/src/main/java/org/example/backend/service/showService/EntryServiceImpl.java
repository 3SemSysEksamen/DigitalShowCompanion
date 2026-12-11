package org.example.backend.service.showService;


import org.example.backend.exceptions.EntryNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.entryDTO.EntryMapper;
import org.example.backend.model.show.Entry;
import org.example.backend.repository.EntryRepository;
import org.example.backend.service.dogService.BreedService;
import org.example.backend.service.dogService.DogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EntryServiceImpl implements EntryService {
    private final EntryRepository entryRepository;
    private final BreedService breedService;
    private final EntryMapper entryMapper;

    public EntryServiceImpl(EntryRepository entryRepository,
                            BreedService breedService,
                            EntryMapper entryMapper) {
        this.entryRepository = entryRepository;
        this.breedService = breedService;
        this.entryMapper = entryMapper;
    }


    @Override
    @Transactional(readOnly = true)
    public EntryBreedDTO getEntryBreedDTO(int showDayId, int breedId) {
        // Racen slås op først: et ukendt breedId skal give "Racen findes ikke",
        // ikke "Ingen tilmeldinger".
        Breed breed = breedService.findById(breedId);
        List<Entry> entries = findByShowDayIdAndBreedId(showDayId, breedId);

        return entryMapper.toEntryBreedDTO(breed, entries);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entry> findByShowDayIdAndBreedId(int showDayId, int breedId) {
        List<Entry> entries = entryRepository.findByShowDay_IdAndDog_Breed_Id(showDayId, breedId);

        if (entries.isEmpty()) {
            throw new EntryNotFoundException("Der er ingen tilmeldinger for racen med id " + breedId + " på udstillingsdagen med id " + showDayId + ".");
        }

        return entries;
    }





}
