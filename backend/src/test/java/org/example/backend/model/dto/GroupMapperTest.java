package org.example.backend.model.dto;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.fciGroupDTO.BreedViewDTO;
import org.example.backend.model.dto.fciGroupDTO.GroupMapper;
import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GroupMapperTest {

    private final GroupMapper mapper = new GroupMapper();

    @Test
    void toCatalogue_keepsOnlyBreedsAndGroupsInRings() {
        Breed inRing = breed(1, "Beagle");
        Breed notInRing = breed(2, "Basset Hound");
        Breed otherGroupNotInRing = breed(3, "Pudel");
        FCIGroup group6 = group(6, inRing, notInRing);
        FCIGroup group9 = group(9, otherGroupNotInRing);

        Ring ring = new Ring();
        ring.setRingName("Ring 3");
        JudgingBlock block = new JudgingBlock();
        block.setBreed(inRing);
        block.setRing(ring);

        List<GroupViewDTO> catalogue = mapper.toCatalogue(List.of(group6, group9), List.of(block));

        // Gruppe 9 har ingen racer i ringene og er væk; Basset Hound er fjernet fra gruppe 6
        assertThat(catalogue).extracting(GroupViewDTO::groupNumber).containsExactly(6);
        assertThat(catalogue.getFirst().breeds()).extracting(BreedViewDTO::name).containsExactly("Beagle");
    }

    private static Breed breed(int id, String name) {
        Breed b = new Breed();
        b.setId(id);
        b.setName(name);
        return b;
    }

    private static FCIGroup group(int number, Breed... breeds) {
        FCIGroup g = new FCIGroup();
        g.setFciGroupNumber(number);
        g.setName("Gruppe " + number);
        g.setBreeds(List.of(breeds));
        return g;
    }
}
