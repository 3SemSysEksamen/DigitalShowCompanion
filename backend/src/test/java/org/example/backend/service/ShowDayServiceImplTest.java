package org.example.backend.service;

import org.example.backend.exceptions.ShowDayNotFoundException;
import org.example.backend.repository.ShowDayRepository;
import org.example.backend.service.showService.ShowDayServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShowDayServiceImplTest {

    @Mock ShowDayRepository showDayRepository;
    @InjectMocks ShowDayServiceImpl showDayService;

    @Test
    void ukendtUdstillingsdag_kasterShowDayNotFound() {
        // Kastede tidligere en rå RuntimeException, som gav 500 i stedet for 404
        when(showDayRepository.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> showDayService.findShowDayById(42))
                .isInstanceOf(ShowDayNotFoundException.class)
                .hasMessage("Udstillingsdagen med id 42 findes ikke.");
    }
}
