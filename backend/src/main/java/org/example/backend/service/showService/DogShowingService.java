package org.example.backend.service.showService;

import org.example.backend.model.show.DogShowing;

import java.util.List;

public interface DogShowingService {
    DogShowing findOrThrow(int dogShowingId);
    List<DogShowing> findByEntryId(int entryId);
}
