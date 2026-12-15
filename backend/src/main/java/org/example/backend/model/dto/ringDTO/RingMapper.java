package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.Judging;
import org.example.backend.model.dto.adressDTO.AddressMapper;
import org.example.backend.model.dto.judgingDTO.JudgingMapper;
import org.example.backend.model.dto.staff.JudgeDTO;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.show.*;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class RingMapper {

    private static final Comparator<RingDogDTO> BY_CATALOGUE_NUMBER =
            Comparator.comparing(RingDogDTO::catalogueNumber, Comparator.nullsLast(Comparator.naturalOrder()));

    private final JudgingMapper judgingMapper;
    private final AddressMapper addressMapper;

    public RingMapper(JudgingMapper judgingMapper, AddressMapper addressMapper) {
        this.judgingMapper = judgingMapper;
        this.addressMapper = addressMapper;
    }

    // ---------- List (en show dag, mange ringe) ----------

    public RingListDTO toList(ShowDay showDay) {
        List<RingListItemDTO> rings = new ArrayList<>();

        for (Ring ring : showDay.getRings()) {
            rings.add(toListItem(ring));
        }

        rings.sort((a, b) -> {
            int numberA = Integer.parseInt(
                    a.ringName().replaceAll("\\D+", "")
            );
            int numberB = Integer.parseInt(
                    b.ringName().replaceAll("\\D+", "")
            );

            return Integer.compare(numberA, numberB);
        });

        return new RingListDTO(
                showDay.getId(),
                showDay.getShowDate(),
                rings
        );
    }

    public RingListItemDTO toListItem(Ring ring) {
        List<JudgingBlock> blocks = ring.getJudgingBlocks();
        return new RingListItemDTO(
                ring.getId(), ring.getRingName(), addressMapper.ringLocationToDTO(ring),
                earliestStart(blocks), distinctBreedNames(blocks));
    }

    // ---------- Details (en ring) ----------

    public RingDetailsDTO toDetails(Ring ring, List<DogShowing> showings, List<JudgeDTO> judges) {
        Map<Integer, List<DogShowing>> showingsByBlockId = groupByBlockId(showings);

        List<RingBreedDTO> breeds = blocksInJudgingOrder(ring).stream()
                .collect(Collectors.groupingBy(JudgingBlock::getBreed, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> toBreed(e.getKey(), e.getValue(), showingsByBlockId))
                .distinct()
                .toList();

        return new RingDetailsDTO(
                ring.getId(),
                ring.getRingName(),
                addressMapper.ringLocationToDTO(ring),
                judges,
                earliestStart(ring.getJudgingBlocks()),
                breeds);
    }

    private RingBreedDTO toBreed(Breed breed, List<JudgingBlock> blocks,
                                 Map<Integer, List<DogShowing>> showingsByBlockId) {
        List<RingClassDTO> classes = blocks.stream()
                .map(b -> toClass(b, showingsByBlockId.getOrDefault(b.getId(), List.of())))
                .toList();
        return new RingBreedDTO(breed.getName(), classes);
    }

    private RingClassDTO toClass(JudgingBlock block, List<DogShowing> showings) {
        List<RingDogDTO> dogs = showings.stream().map(this::toDog).sorted(BY_CATALOGUE_NUMBER).toList();
        return new RingClassDTO(block.getDogClass().name(), block.getSex(), block.getPlannedStart(), dogs);
    }

    private RingDogDTO toDog(DogShowing showing) {
        Entry entry = showing.getEntry();
        Dog dog = entry.getDog();
        return new RingDogDTO(
                dog.getId(), entry.getId(), dog.getName(), entry.getCatalogueNumber(),
                showing.getPlannedEntrance(), showing.getActualEntrance(),
                showing.isAbsent(),
                judgingMapper.toDTO(showing.getJudging()));
    }

    // ---------- Hjælpemetoder ----------

    private List<JudgingBlock> blocksInJudgingOrder(Ring ring) {
        return ring.getJudgingBlocks().stream()
                .sorted(Comparator.comparingInt(JudgingBlock::getSortOrder))
                .toList();
    }

    private Map<Integer, List<DogShowing>> groupByBlockId(List<DogShowing> showings) {
        return showings.stream().collect(Collectors.groupingBy(s -> s.getJudgingBlock().getId()));
    }

    private LocalTime earliestStart(List<JudgingBlock> blocks) {
        return blocks.stream().map(JudgingBlock::getPlannedStart)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
    }

    private List<String> distinctBreedNames(List<JudgingBlock> blocks) {
        return blocks.stream().map(b -> b.getBreed().getName()).distinct().toList();
    }
}
