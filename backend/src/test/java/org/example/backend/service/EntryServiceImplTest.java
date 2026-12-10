package org.example.backend.service;

import org.example.backend.exceptions.BreedNotFoundException;
import org.example.backend.exceptions.EntryNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.dto.entryDTO.EntryMapper;
import org.example.backend.repository.EntryRepository;
import org.example.backend.service.dogService.BreedService;
import org.example.backend.service.showService.EntryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntryServiceImplTest {

    @Mock EntryRepository entryRepository;
    @Mock BreedService breedService;
    @Mock EntryMapper entryMapper;
    @InjectMocks EntryServiceImpl entryService;

    @Test
    void ukendtRace_kasterBreedNotFound_foerTilmeldingerSlaasOp() {
        when(breedService.findById(99)).thenThrow(new BreedNotFoundException(99));

        assertThatThrownBy(() -> entryService.getEntryBreedDTO(1, 99))
                .isInstanceOf(BreedNotFoundException.class);
        verifyNoInteractions(entryRepository);
    }

    @Test
    void raceUdenTilmeldinger_kasterEntryNotFound() {
        when(breedService.findById(5)).thenReturn(new Breed());
        when(entryRepository.findByShowDay_IdAndDog_Breed_Id(anyInt(), anyInt())).thenReturn(List.of());

        assertThatThrownBy(() -> entryService.getEntryBreedDTO(1, 5))
                .isInstanceOf(EntryNotFoundException.class);
        verify(entryRepository).findByShowDay_IdAndDog_Breed_Id(1, 5);
    }
}
