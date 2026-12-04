package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.fciGroupDTO.BreedViewDTO;
import org.example.backend.model.dto.fciGroupDTO.GroupMapper;
import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.repository.dogRepository.FCIGroupRepository;
import org.example.backend.repository.showRepository.JudgingBlockRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FCIGroupServiceImpl implements FCIGroupService {

    private final FCIGroupRepository fciGroupRepository;
    private final JudgingBlockRepository judgingBlockRepository;
    private final GroupMapper groupMapper;

    public FCIGroupServiceImpl(FCIGroupRepository fciGroupRepository,
                               JudgingBlockRepository judgingBlockRepository,
                               GroupMapper groupMapper) {
        this.fciGroupRepository = fciGroupRepository;
        this.judgingBlockRepository = judgingBlockRepository;
        this.groupMapper = groupMapper;
    }

    public List<GroupViewDTO> getCatalogueForShowDay(int showDayId) {
        List<FCIGroup> groups = fciGroupRepository.findAll();
        List<JudgingBlock> blocksForDay = judgingBlockRepository.findByRing_ShowDay_Id(showDayId);
        return groupMapper.toCatalogue(groups, blocksForDay);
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