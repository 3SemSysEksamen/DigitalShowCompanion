package org.example.backend.service.dogService;

import org.example.backend.exceptions.CatalogueNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.fciGroupDTO.BreedViewDTO;
import org.example.backend.model.dto.fciGroupDTO.GroupMapper;
import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.repository.dogRepository.FCIGroupRepository;
import org.example.backend.repository.showRepository.JudgingBlockRepository;
import org.example.backend.service.showService.ShowDayService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FCIGroupServiceImpl implements FCIGroupService {

    private final FCIGroupRepository fciGroupRepository;
    private final JudgingBlockRepository judgingBlockRepository;
    private final GroupMapper groupMapper;
    private final ShowDayService showDayService;

    public FCIGroupServiceImpl(FCIGroupRepository fciGroupRepository,
                               JudgingBlockRepository judgingBlockRepository,
                               GroupMapper groupMapper,
                               ShowDayService showDayService) {
        this.fciGroupRepository = fciGroupRepository;
        this.judgingBlockRepository = judgingBlockRepository;
        this.groupMapper = groupMapper;
        this.showDayService = showDayService;
    }

    public List<GroupViewDTO> getCatalogueForShowDay(int showDayId) {
        // En ukendt dag skal give 404, ikke et tomt katalog. Ellers viser frontenden
        // "Kataloget er ikke offentliggjort endnu" for en dag, der slet ikke findes.
        showDayService.findShowDayById(showDayId);

        // Uden JudgingBlocks er der ingen ringe og dermed intet katalog for dagen endnu
        List<JudgingBlock> blocksForDay = judgingBlockRepository.findByRing_ShowDay_Id(showDayId);
        if (blocksForDay.isEmpty()) {
            throw new CatalogueNotFoundException(showDayId);
        }
        return groupMapper.toCatalogue(fciGroupRepository.findAll(), blocksForDay);
    }

    @Override
    public List<FCIGroup> getFCIGroups() { return List.of(); }

    @Override
    public void saveFCIGroup(FCIGroup fciGroup) { }

    @Override
    public List<Breed> getBreedsInGroup(int fciGroupId) {
        return fciGroupRepository.findById(fciGroupId)
                .map(FCIGroup::getBreeds)
                .orElse(Collections.emptyList());
    }
}