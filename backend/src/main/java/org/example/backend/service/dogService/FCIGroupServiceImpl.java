package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.fciGroupDTO.BreedViewDTO;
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

    public FCIGroupServiceImpl(FCIGroupRepository fciGroupRepository, JudgingBlockRepository judgingBlockRepository) {
        this.fciGroupRepository = fciGroupRepository;
        this.judgingBlockRepository = judgingBlockRepository;
    }

    @Override
    public List<FCIGroup> getFCIGroups() {
        return List.of();
    }

    @Override
    public void saveFCIGroup(FCIGroup fciGroup) {

    }

    // flyttet herind for renere separation af ansvar fremfor i breedservice
    public List<Breed> getBreedsInGroup(int FCIGroupId) {
        return fciGroupRepository.findById(FCIGroupId)
                .map(FCIGroup::getBreeds)
                .orElse(Collections.emptyList());
    }

    // henter 1 dto pr gruppe for den gældende dag
    // TODO: flyt mapping i egen klasse
    public List<GroupViewDTO> getCatalogueForShowDay(int showDayId) {
        List<FCIGroup> groups = fciGroupRepository.findAll();
        // JPA derived query =  judgingblock -> ring -> showday -> id -> showdayid
        List<JudgingBlock> blocksForDay = judgingBlockRepository.findByRing_ShowDay_Id(showDayId);

        // mapper breed Id -> ring
        // K = breed ID
        Map<Integer, List<String>> breedToRingsMap = new HashMap<>();
        for (JudgingBlock block : blocksForDay) {
            if (block.getBreed() != null && block.getRing() != null) {
                breedToRingsMap
                        // lambda -> hvis key ikke er mappet endnu, beregn og map den
                        .computeIfAbsent(block.getBreed().getId(), k -> new ArrayList<>())
                        .add(block.getRing().getRingName());
            }
        }

        List<GroupViewDTO> result = new ArrayList<>();

        // for hver gruppe lægger vi vores breed dto ind
        for (FCIGroup group : groups) {
            List<BreedViewDTO> breedDTOs = new ArrayList<>();

            if (group.getBreeds() != null) {
                for (Breed breed : group.getBreeds()) {
                    // getordefault = hvis breedid er mappet -> returner ringene.
                    // hvis ikke, fallback til default = ny arraylist her.
                    // dvs. racer som ikke bedømmes den dag får bare en tom ringliste -> undgå npe
                    List<String> rings = breedToRingsMap.getOrDefault(breed.getId(), new ArrayList<>())
                            // vi smider duplicates så vores card viser ring 1x
                            .stream().distinct().collect(Collectors.toList());

                    // 1. opret breed record
                    BreedViewDTO breedDTO = new BreedViewDTO(
                            breed.getId(),
                            breed.getName(),
                            breed.getPicture(),
                            rings
                    );
                    breedDTOs.add(breedDTO);
                }
            }

            // 2. opret group med den fulde liste af breeds
            GroupViewDTO groupDTO = new GroupViewDTO(
                    group.getFciGroupNumber(),
                    group.getName(),
                    breedDTOs
            );

            result.add(groupDTO);
        }

        // disse sorteres efter gruppenr -> renere view. comparator factory metode
        result.sort(Comparator.comparingInt(GroupViewDTO::groupNumber));
        return result;
    }

}