package org.example.backend.service.showService;

import org.example.backend.model.dto.showDTO.ShowDetailsDTO;

public interface ShowPageService {
    ShowDetailsDTO getShowPage(int showId);
}
