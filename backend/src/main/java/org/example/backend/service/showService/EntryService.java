package org.example.backend.service.showService;

import org.example.backend.model.show.Entry;

import java.util.List;

public interface EntryService {
    List<Entry> findByBreedIdAndShowDayId(int breedId, int showDayId);
}
