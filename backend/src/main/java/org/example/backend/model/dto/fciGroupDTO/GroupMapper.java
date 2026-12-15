package org.example.backend.model.dto.fciGroupDTO;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.show.JudgingBlock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GroupMapper {
    @Value("${breed.images.base-url:}")
    private String imageBaseUrl;

    /** Med breed id som key -> mapper hvilke ringe racerne er i. */
    public Map<Integer, List<String>> breedIdToRingNames(List<JudgingBlock> blocksForDay) {
        Map<Integer, List<String>> result = new HashMap<>();
        for (JudgingBlock block : blocksForDay) {
            if (block.getBreed() == null || block.getRing() == null) continue;
            result.computeIfAbsent(block.getBreed().getId(), k -> new ArrayList<>())
                    .add(block.getRing().getRingName());
        }
        // undgår dupes i vores DTO
        result.replaceAll((id, names) -> names.stream().distinct().toList());
        return result;
    }

    public BreedViewDTO toBreedView(Breed breed, Map<Integer, List<String>> breedIdToRings) {
        return new BreedViewDTO(
                breed.getId(),
                breed.getName(),
                (breed.getImagePath() != null
                        ? imageBaseUrl + breed.getImagePath()
                        : null),
                breedIdToRings.getOrDefault(breed.getId(), List.of())
        );
    }

    public GroupViewDTO toGroupView(FCIGroup group, Map<Integer, List<String>> breedIdToRings) {
        // Kun racer, der er sat i en ring på dagen. De andre har ingen tilmeldinger,
        // så deres raceside ville give 404.
        List<BreedViewDTO> breeds = group.getBreeds() == null
                ? List.of()
                : group.getBreeds().stream()
                .filter(b -> breedIdToRings.containsKey(b.getId()))
                .map(b -> toBreedView(b, breedIdToRings))
                .toList();

        return new GroupViewDTO(
                group.getFciGroupNumber(),
                group.getName(),
                breeds
        );
    }

    public List<GroupViewDTO> toCatalogue(List<FCIGroup> groups, List<JudgingBlock> blocksForDay) {
        Map<Integer, List<String>> breedIdToRings = breedIdToRingNames(blocksForDay);
        return groups.stream()
                .map(g -> toGroupView(g, breedIdToRings))
                .filter(g -> !g.breeds().isEmpty()) // kun grupper med racer i ringene
                .sorted(Comparator.comparingInt(GroupViewDTO::groupNumber))
                .toList();
    }
}