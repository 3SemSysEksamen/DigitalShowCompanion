package org.example.backend.service.resultService;

import org.example.backend.exceptions.DogShowingNotFoundException;
import org.example.backend.exceptions.ImportRowException;
import org.example.backend.exceptions.JudgingNotFoundException;
import org.example.backend.judging.JudgingFacts;
import org.example.backend.judging.JudgingRules;
import org.example.backend.model.Award;
import org.example.backend.model.Judging;
import org.example.backend.model.StaffAssignment;
import org.example.backend.model.dto.importDTO.ImportMapper;
import org.example.backend.model.dto.importDTO.ImportOutcome;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedResultDTO;
import org.example.backend.model.dto.importDTO.ResultImportRequest.ResultImportRow;
import org.example.backend.model.enums.AwardType;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.enums.ShowType;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.repository.resultRepository.JudgingRepository;
import org.example.backend.service.showService.DogShowingService;
import org.example.backend.service.showService.ShowDayService;
import org.example.backend.service.showService.StaffAssignmentService;
import org.example.backend.utils.ImportBatchRunner;
import org.example.backend.utils.JudgingTimeConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JudgingServiceImpl implements JudgingService {
    private final JudgingRepository judgingRepository;
    private final DogShowingService dogShowingService;
    private final StaffAssignmentService staffAssignmentService;
    private final ShowDayService showDayService;
    private final ImportMapper importMapper;
    private final TransactionTemplate transactionTemplate;

    public JudgingServiceImpl(JudgingRepository judgingRepository,
                              DogShowingService dogShowingService,
                              StaffAssignmentService staffAssignmentService,
                              ShowDayService showDayService,
                              ImportMapper importMapper,
                              TransactionTemplate transactionTemplate) {
        this.judgingRepository = judgingRepository;
        this.dogShowingService = dogShowingService;
        this.staffAssignmentService = staffAssignmentService;
        this.showDayService = showDayService;
        this.importMapper = importMapper;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public ImportSummaryDTO importResults(List<ResultImportRow> rows) {
        return ImportBatchRunner.run(rows, transactionTemplate, this::importResult);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportedResultDTO> findImportedResults(int showDayId) {
        showDayService.findShowDayById(showDayId); // 404, hvis dagen ikke findes
        return judgingRepository.findByDogShowing_Entry_ShowDay_IdOrderByIdAsc(showDayId).stream()
                .map(importMapper::toImportedResultDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteResult(int dogShowingId) {
        // Nulstiller fremvisningen: fjerner bedømmelsen og/eller "ikke mødt"
        DogShowing showing = dogShowingService.findOrThrow(dogShowingId);
        Optional<Judging> judging = judgingRepository.findByDogShowing_Id(dogShowingId);
        if (judging.isEmpty() && !showing.isAbsent()) {
            throw new JudgingNotFoundException(dogShowingId);
        }
        showing.setAbsent(false);
        judging.ifPresent(j -> {
            showing.setJudging(null);
            judgingRepository.delete(j);
        });
    }

    /**
     * "Ikke mødt": hunden bliver stående i kataloget, men markeres fraværende,
     * når ringsekretæren krydser den af. En allerede bedømt hund kan ikke meldes fraværende.
     */
    private ImportOutcome markAbsent(DogShowing showing) {
        if (showing.isAbsent()) {
            return ImportOutcome.UNCHANGED;
        }
        if (judgingRepository.findByDogShowing_Id(showing.getId()).isPresent()) {
            throw new ImportRowException("Fremvisning " + showing.getId()
                    + " er allerede bedømt og kan ikke meldes \"ikke mødt\".");
        }
        showing.setAbsent(true);
        return ImportOutcome.UPDATED;
    }

    /**
     * Én række: opretter eller erstatter bedømmelsen for fremvisningen. Samme række
     * sendt igen giver UNCHANGED. Bedømmelsen valideres mod JudgingRules før den gemmes.
     */
    ImportOutcome importResult(ResultImportRow row) {
        DogShowing showing = resolveShowing(row);
        if (Boolean.TRUE.equals(row.absent())) {
            return markAbsent(showing);
        }
        if (showing.isAbsent()) {
            throw new ImportRowException("Hunden er meldt \"ikke mødt\" i fremvisning " + showing.getId()
                    + ". Nulstil med DELETE /api/v1/results/" + showing.getId() + " først.");
        }
        JudgingBlock block = showing.getJudgingBlock();
        if (block == null) {
            throw new ImportRowException("Fremvisning " + showing.getId() + " er ikke placeret i en bedømmelsesblok.");
        }
        // En bedømmelsesblok har altid en dommer. Uden dommer er der ingen bedømmelse at gemme.
        StaffAssignment judge = staffAssignmentService.findJudgeForBlock(block.getId())
                .orElseThrow(() -> new ImportRowException("Bedømmelsesblok " + block.getId() + " har ingen dommer."));

        Grade grade = parseGrade(row.grade());
        Instant judgedAt = parseJudgedAt(row.judgedAt());
        boolean hasCk = Boolean.TRUE.equals(row.hasCk());
        Set<AwardType> awards = parseAwards(row.awards());

        validateAgainstRules(showing, block, grade, hasCk, row, awards);

        Judging existing = judgingRepository.findByDogShowing_Id(showing.getId()).orElse(null);
        if (existing != null && sameJudging(existing, grade, judgedAt, hasCk, row, awards, judge)) {
            return ImportOutcome.UNCHANGED;
        }

        Judging judging = existing != null ? existing : new Judging();
        judging.setDogShowing(showing);
        judging.setJudge(judge);
        judging.setGrade(grade);
        judging.setJudgedAt(judgedAt);
        judging.setHasCk(hasCk);
        judging.setClassPlacement(row.classPlacement());
        judging.setSexPlacement(row.sexPlacement());
        judging.setCritique(row.critique());
        if (!awardTypes(judging).equals(awards)) {
            judging.getAwards().clear(); // orphanRemoval sletter de gamle præmier
            for (AwardType type : awards) {
                Award award = new Award();
                award.setAwardType(type);
                judging.addAward(award);
            }
        }
        judgingRepository.save(judging);
        return existing != null ? ImportOutcome.UPDATED : ImportOutcome.CREATED;
    }

    private DogShowing resolveShowing(ResultImportRow row) {
        if (row.dogShowingId() != null) {
            return dogShowingService.findOrThrow(row.dogShowingId());
        }
        if (row.entryId() == null) {
            throw new ImportRowException("Angiv dogShowingId eller entryId.");
        }
        List<DogShowing> showings = dogShowingService.findByEntryId(row.entryId());
        if (showings.isEmpty()) {
            throw new DogShowingNotFoundException("Tilmeldingen med id " + row.entryId() + " har ingen fremvisning i kataloget.");
        }
        if (showings.size() > 1) {
            throw new ImportRowException("Tilmeldingen med id " + row.entryId()
                    + " har flere fremvisninger. Angiv dogShowingId.");
        }
        return showings.getFirst();
    }

    /** Projektets egne bedømmelsesregler, jf. JudgingRules (samme egenkontrol som seedet). */
    private void validateAgainstRules(DogShowing showing, JudgingBlock block, Grade grade, boolean hasCk,
                                      ResultImportRow row, Set<AwardType> awards) {
        DogClass dogClass = block.getDogClass() != null ? block.getDogClass() : showing.getEntry().getDogClass();
        ShowType showType = block.getRing() != null ? block.getRing().getShowDay().getDogShow().getShowType() : null;

        // Excellent i samme blok (race/køn/klasse), inkl. denne hund, afgør om Very Good må placeres
        long othersExcellent = block.getDogShowingList() == null ? 0 : block.getDogShowingList().stream()
                .filter(other -> other.getId() != showing.getId())
                .filter(other -> other.getJudging() != null && other.getJudging().getGrade() == Grade.EXCELLENT)
                .count();
        int excellentInClass = (int) othersExcellent + (grade == Grade.EXCELLENT ? 1 : 0);

        JudgingFacts facts = new JudgingFacts(dogClass, grade, hasCk, row.classPlacement(), row.sexPlacement(), showType);
        List<String> errors = JudgingRules.validate(facts, awards, excellentInClass);
        if (!errors.isEmpty()) {
            throw new ImportRowException("Bedømmelsen strider mod reglerne: " + String.join("; ", errors) + ".");
        }
    }

    private boolean sameJudging(Judging j, Grade grade, Instant judgedAt, boolean hasCk,
                                ResultImportRow row, Set<AwardType> awards, StaffAssignment judge) {
        return j.getGrade() == grade
                && Objects.equals(j.getJudgedAt(), judgedAt)
                && j.isHasCk() == hasCk
                && Objects.equals(j.getClassPlacement(), row.classPlacement())
                && Objects.equals(j.getSexPlacement(), row.sexPlacement())
                && Objects.equals(j.getCritique(), row.critique())
                && awardTypes(j).equals(awards)
                && Objects.equals(j.getJudge() != null ? j.getJudge().getId() : null,
                                  judge != null ? judge.getId() : null);
    }

    private Set<AwardType> awardTypes(Judging judging) {
        return judging.getAwards().stream()
                .map(Award::getAwardType)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(AwardType.class)));
    }

    private Grade parseGrade(String value) {
        if (value == null || value.isBlank()) {
            throw new ImportRowException("grade mangler.");
        }
        try {
            return Grade.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ImportRowException("Ukendt grade '" + value + "'. Gyldige værdier: "
                    + Arrays.toString(Grade.values()) + ".");
        }
    }

    private Instant parseJudgedAt(String value) {
        if (value == null || value.isBlank()) {
            throw new ImportRowException("judgedAt mangler.");
        }
        try {
            return JudgingTimeConverter.toEntityTime(OffsetDateTime.parse(value.trim()));
        } catch (DateTimeParseException e) {
            throw new ImportRowException("Ugyldig judgedAt '" + value
                    + "'. Brug ISO-8601 med offset, fx 2026-12-05T10:17:00+01:00.");
        }
    }

    private Set<AwardType> parseAwards(List<String> values) {
        Set<AwardType> awards = EnumSet.noneOf(AwardType.class);
        if (values == null) return awards;
        for (String value : values) {
            try {
                awards.add(AwardType.valueOf(value.trim().toUpperCase()));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new ImportRowException("Ukendt award '" + value + "'. Gyldige værdier: "
                        + Arrays.toString(AwardType.values()) + ".");
            }
        }
        return awards;
    }
}
