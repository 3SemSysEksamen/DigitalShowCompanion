package org.example.backend.controller;


import org.example.backend.model.dto.searchDTO.SearchResultDTO;
import org.example.backend.service.seachService.SearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@CrossOrigin("*")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public List<SearchResultDTO> search(@RequestParam("q") String query,
                                        @RequestParam(value = "showDayId", required = false) Integer showDayId) {
        return searchService.search(showDayId, query);
    }
}
