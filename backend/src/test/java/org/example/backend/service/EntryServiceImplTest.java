package org.example.backend.service;

import org.example.backend.exceptions.BreedNotFoundException;
import org.example.backend.exceptions.EntryNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.entryDTO.EntryMapper;
import org.example.backend.model.dto.importDTO.EntryImportRequest.EntryImportRow;
import org.example.backend.model.dto.importDTO.ImportMapper;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.EntryRepository;
import org.example.backend.service.dogService.BreedService;
import org.example.backend.service.dogService.DogRegistrationNumberService;
import org.example.backend.service.dogService.DogService;
import org.example.backend.service.showService.EntryServiceImpl;
import org.example.backend.service.showService.ShowDayService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntryServiceImplTest {

    @Mock EntryRepository entryRepository;
    @Mock BreedService breedService;
    @Mock EntryMapper entryMapper;
    @Mock DogService dogService;
    @Mock DogRegistrationNumberService registrationNumberService;
    @Mock ShowDayService showDayService;
    EntryServiceImpl entryService;

    @BeforeEach
    void setUp() {
        // Transaktionerne er uden betydning i unit-testen: en mock-manager gør dem til no-ops
        TransactionTemplate tx = new TransactionTemplate(mock(PlatformTransactionManager.class));
        entryService = new EntryServiceImpl(entryRepository, breedService, entryMapper, dogService,
                registrationNumberService, showDayService, new ImportMapper(), tx);
    }

    @Test
    void unknownBreed_throwsBreedNotFoundBeforeLookingUpEntries() {
        when(breedService.findById(99)).thenThrow(new BreedNotFoundException(99));

        assertThatThrownBy(() -> entryService.getEntryBreedDTO(1, 99))
                .isInstanceOf(BreedNotFoundException.class);
        verifyNoInteractions(entryRepository);
    }

    @Test
    void breedWithoutEntries_throwsEntryNotFound() {
        when(breedService.findById(5)).thenReturn(new Breed());
        when(entryRepository.findByShowDay_IdAndDog_Breed_Id(anyInt(), anyInt())).thenReturn(List.of());

        assertThatThrownBy(() -> entryService.getEntryBreedDTO(1, 5))
                .isInstanceOf(EntryNotFoundException.class);
        verify(entryRepository).findByShowDay_IdAndDog_Breed_Id(1, 5);
    }

    // ------------------------------------------------------------------ import

    @Test
    void importEntries_newRow_createsEntry() {
        givenDogAndDay();
        when(entryRepository.findByDog_IdAndShowDay_Id(7, 3)).thenReturn(List.of());

        ImportSummaryDTO summary = entryService.importEntries(List.of(new EntryImportRow(7, null, 3, "aaben")));

        assertThat(summary.created()).isEqualTo(1);
        assertThat(summary.errors()).isEmpty();
        ArgumentCaptor<Entry> saved = ArgumentCaptor.forClass(Entry.class);
        verify(entryRepository).save(saved.capture());
        assertThat(saved.getValue().getDogClass()).isEqualTo(DogClass.AABEN);
    }

    @Test
    void importEntries_sameRowAgain_isUnchangedAndNotSaved() {
        givenDogAndDay();
        Entry existing = new Entry();
        existing.setDogClass(DogClass.AABEN);
        when(entryRepository.findByDog_IdAndShowDay_Id(7, 3)).thenReturn(List.of(existing));

        ImportSummaryDTO summary = entryService.importEntries(List.of(new EntryImportRow(7, null, 3, "AABEN")));

        assertThat(summary.unchanged()).isEqualTo(1);
        verify(entryRepository, never()).save(any());
    }

    @Test
    void importEntries_badRowIsReportedWithoutStoppingTheBatch() {
        givenDogAndDay();
        when(entryRepository.findByDog_IdAndShowDay_Id(7, 3)).thenReturn(List.of());

        ImportSummaryDTO summary = entryService.importEntries(List.of(
                new EntryImportRow(7, null, 3, "FINDES_IKKE"),
                new EntryImportRow(7, null, 3, "AABEN")));

        assertThat(summary.created()).isEqualTo(1);
        assertThat(summary.errors()).singleElement()
                .satisfies(e -> {
                    assertThat(e.index()).isZero();
                    assertThat(e.message()).contains("dogClass");
                });
    }

    @Test
    void importEntries_changingClassOfCataloguedEntry_isRejected() {
        givenDogAndDay();
        Entry existing = new Entry();
        existing.setDogClass(DogClass.JUNIOR);
        existing.setDogShowings(Set.of(new DogShowing()));
        when(entryRepository.findByDog_IdAndShowDay_Id(7, 3)).thenReturn(List.of(existing));

        ImportSummaryDTO summary = entryService.importEntries(List.of(new EntryImportRow(7, null, 3, "AABEN")));

        assertThat(summary.errors()).hasSize(1);
        assertThat(existing.getDogClass()).isEqualTo(DogClass.JUNIOR);
        verify(entryRepository, never()).save(any());
    }

    private void givenDogAndDay() {
        Dog dog = new Dog();
        dog.setId(7);
        dog.setBirthDate(LocalDate.of(2022, 1, 1));
        ShowDay day = new ShowDay();
        day.setId(3);
        day.setShowDate(LocalDate.of(2026, 12, 5));
        when(dogService.getDogEntityById(7)).thenReturn(dog);
        when(showDayService.findShowDayById(3)).thenReturn(day);
    }
}
