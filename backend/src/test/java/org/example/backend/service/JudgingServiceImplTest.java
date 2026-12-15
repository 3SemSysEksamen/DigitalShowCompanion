package org.example.backend.service;

import org.example.backend.exceptions.JudgingNotFoundException;
import org.example.backend.model.Award;
import org.example.backend.model.Judging;
import org.example.backend.model.StaffAssignment;
import org.example.backend.model.dto.importDTO.ImportMapper;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ResultImportRequest.ResultImportRow;
import org.example.backend.model.enums.AwardType;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.enums.ShowType;
import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.resultRepository.JudgingRepository;
import org.example.backend.service.resultService.JudgingServiceImpl;
import org.example.backend.service.showService.DogShowingService;
import org.example.backend.service.showService.ShowDayService;
import org.example.backend.service.showService.StaffAssignmentService;
import org.junit.jupiter.api.BeforeEach;
import org.example.backend.utils.AppZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JudgingServiceImplTest {

    @Mock JudgingRepository judgingRepository;
    @Mock DogShowingService dogShowingService;
    @Mock StaffAssignmentService staffAssignmentService;
    @Mock ShowDayService showDayService;
    JudgingServiceImpl judgingService;

    DogShowing showing;
    StaffAssignment judge;

    @BeforeEach
    void setUp() {
        // Transaktionerne er uden betydning i unit-testen: en mock-manager gør dem til no-ops
        TransactionTemplate tx = new TransactionTemplate(mock(PlatformTransactionManager.class));
        judgingService = new JudgingServiceImpl(judgingRepository, dogShowingService, staffAssignmentService,
                showDayService, new ImportMapper(), tx);

        // Åben klasse på en national udstilling, blok 11 med dommer-assignment 42
        DogShow show = new DogShow();
        show.setShowType(ShowType.NATIONAL_CAC);
        ShowDay day = new ShowDay();
        day.setDogShow(show);
        Ring ring = new Ring();
        ring.setShowDay(day);
        JudgingBlock block = new JudgingBlock();
        block.setId(11);
        block.setRing(ring);
        block.setDogClass(DogClass.AABEN);
        block.setDogShowingList(new ArrayList<>());
        Entry entry = new Entry();
        entry.setDogClass(DogClass.AABEN);
        showing = new DogShowing();
        showing.setId(5);
        showing.setEntry(entry);
        showing.setJudgingBlock(block);
        judge = new StaffAssignment();
        judge.setId(42);
    }

    private ResultImportRow excellentWithCk() {
        return new ResultImportRow(5, null, "EXCELLENT", "2026-12-05T10:17:00+01:00",
                true, 1, null, "Fin hund", List.of("CAC"), null);
    }

    @Test
    void importResults_newResult_isCreatedWithTheBlocksJudge() {
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(staffAssignmentService.findJudgeForBlock(11)).thenReturn(Optional.of(judge));
        when(judgingRepository.findByDogShowing_Id(5)).thenReturn(Optional.empty());

        ImportSummaryDTO summary = judgingService.importResults(List.of(excellentWithCk()));

        assertThat(summary.created()).isEqualTo(1);
        ArgumentCaptor<Judging> saved = ArgumentCaptor.forClass(Judging.class);
        verify(judgingRepository).save(saved.capture());
        assertThat(saved.getValue().getJudge()).isSameAs(judge);
        // +01:00 er dansk vintertid, så den lokale tid er uændret
        assertThat(saved.getValue().getJudgedAt()).isEqualTo(AppZone.toInstant(LocalDateTime.of(2026, 12, 5, 10, 17)));
        assertThat(saved.getValue().getAwards()).extracting(Award::getAwardType).containsExactly(AwardType.CAC);
    }

    @Test
    void importResults_sameResultAgain_isUnchangedAndNotSaved() {
        Judging existing = new Judging();
        existing.setJudge(judge);
        existing.setGrade(Grade.EXCELLENT);
        existing.setJudgedAt(AppZone.toInstant(LocalDateTime.of(2026, 12, 5, 10, 17)));
        existing.setHasCk(true);
        existing.setClassPlacement(1);
        existing.setCritique("Fin hund");
        Award cac = new Award();
        cac.setAwardType(AwardType.CAC);
        existing.addAward(cac);
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(staffAssignmentService.findJudgeForBlock(11)).thenReturn(Optional.of(judge));
        when(judgingRepository.findByDogShowing_Id(5)).thenReturn(Optional.of(existing));

        // Samme tidspunkt i UTC skal også genkendes som uændret
        ResultImportRow sameInUtc = new ResultImportRow(5, null, "EXCELLENT", "2026-12-05T09:17:00Z",
                true, 1, null, "Fin hund", List.of("CAC"), null);
        ImportSummaryDTO summary = judgingService.importResults(List.of(sameInUtc));

        assertThat(summary.unchanged()).isEqualTo(1);
        verify(judgingRepository, never()).save(any());
    }

    @Test
    void importResults_ruleViolationIsReportedWithoutStoppingTheBatch() {
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(staffAssignmentService.findJudgeForBlock(11)).thenReturn(Optional.of(judge));
        when(judgingRepository.findByDogShowing_Id(5)).thenReturn(Optional.empty());
        // CK kræver Excellent
        ResultImportRow veryGoodWithCk = new ResultImportRow(5, null, "VERY_GOOD", "2026-12-05T10:17:00+01:00",
                true, null, null, null, List.of(), null);

        ImportSummaryDTO summary = judgingService.importResults(List.of(veryGoodWithCk, excellentWithCk()));

        assertThat(summary.created()).isEqualTo(1);
        assertThat(summary.errors()).singleElement()
                .satisfies(e -> {
                    assertThat(e.index()).isZero();
                    assertThat(e.message()).contains("CK kræver EXCELLENT");
                });
    }

    @Test
    void importResults_absentRow_marksShowingAsNotPresent() {
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(judgingRepository.findByDogShowing_Id(5)).thenReturn(Optional.empty());
        ResultImportRow absent = new ResultImportRow(5, null, null, null, null, null, null, null, null, true);

        ImportSummaryDTO summary = judgingService.importResults(List.of(absent));

        assertThat(summary.updated()).isEqualTo(1);
        assertThat(showing.isAbsent()).isTrue();
        verify(judgingRepository, never()).save(any());
    }

    @Test
    void importResults_blockWithoutJudge_isRejected() {
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(staffAssignmentService.findJudgeForBlock(11)).thenReturn(Optional.empty());

        ImportSummaryDTO summary = judgingService.importResults(List.of(excellentWithCk()));

        assertThat(summary.errors()).singleElement()
                .satisfies(e -> assertThat(e.message()).contains("har ingen dommer"));
        verify(judgingRepository, never()).save(any());
    }

    @Test
    void deleteResult_withoutJudging_throwsNotFound() {
        when(dogShowingService.findOrThrow(5)).thenReturn(showing);
        when(judgingRepository.findByDogShowing_Id(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> judgingService.deleteResult(5))
                .isInstanceOf(JudgingNotFoundException.class);
        verify(judgingRepository, never()).delete(any());
    }
}
