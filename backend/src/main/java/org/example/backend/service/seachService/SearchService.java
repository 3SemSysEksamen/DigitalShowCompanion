package org.example.backend.service.seachService;

import org.example.backend.model.dto.searchDTO.SearchResultDTO;

import java.util.List;

public interface SearchService {
    List<SearchResultDTO> search(Integer showDayId, String query);
}
