package org.example.backend.service.showService;

import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.show.Entry;

import java.util.List;

public interface EntryService {
    List<Entry> findByShowDayIdAndBreedId(int showDayId, int breedId);
    EntryBreedDTO getEntryBreedDTO(int showDayId, int breedId);
}
