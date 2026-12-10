package org.example.backend.service;

import org.example.backend.exceptions.ShowDayNotFoundException;
import org.example.backend.model.dto.fciGroupDTO.GroupMapper;
import org.example.backend.repository.dogRepository.FCIGroupRepository;
import org.example.backend.repository.showRepository.JudgingBlockRepository;
import org.example.backend.service.dogService.FCIGroupServiceImpl;
import org.example.backend.service.showService.ShowDayService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FCIGroupServiceImplTest {

    @Mock FCIGroupRepository fciGroupRepository;
    @Mock JudgingBlockRepository judgingBlockRepository;
    @Mock GroupMapper groupMapper;
    @Mock ShowDayService showDayService;
    @InjectMocks FCIGroupServiceImpl fciGroupService;

    @Test
    void katalogForUkendtUdstillingsdag_kasterShowDayNotFound() {
        // Gav tidligere et tomt katalog, som frontenden viste som "ikke offentliggjort endnu"
        when(showDayService.findShowDayById(42)).thenThrow(new ShowDayNotFoundException(42));

        assertThatThrownBy(() -> fciGroupService.getCatalogueForShowDay(42))
                .isInstanceOf(ShowDayNotFoundException.class);
        verifyNoInteractions(judgingBlockRepository);
    }
}
