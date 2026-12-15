package org.example.backend.service.showService;


import org.example.backend.exceptions.EntryNotFoundException;
import org.example.backend.exceptions.ImportRowException;
import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.entryDTO.EntryMapper;
import org.example.backend.model.dto.importDTO.EntryImportRequest.EntryImportRow;
import org.example.backend.model.dto.importDTO.ImportMapper;
import org.example.backend.model.dto.importDTO.ImportOutcome;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedEntryDTO;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.ShowDay;
import org.example.backend.repository.EntryRepository;
import org.example.backend.service.dogService.BreedService;
import org.example.backend.service.dogService.DogRegistrationNumberService;
import org.example.backend.service.dogService.DogService;
import org.example.backend.utils.ImportBatchRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

@Service
public class EntryServiceImpl implements EntryService {
    private final EntryRepository entryRepository;
    private final BreedService breedService;
    private final EntryMapper entryMapper;
    private final DogService dogService;
    private final DogRegistrationNumberService registrationNumberService;
    private final ShowDayService showDayService;
    private final ImportMapper importMapper;
    private final TransactionTemplate transactionTemplate;

    public EntryServiceImpl(EntryRepository entryRepository,
                            BreedService breedService,
                            EntryMapper entryMapper,
                            DogService dogService,
                            DogRegistrationNumberService registrationNumberService,
                            ShowDayService showDayService,
                            ImportMapper importMapper,
                            TransactionTemplate transactionTemplate) {
        this.entryRepository = entryRepository;
        this.breedService = breedService;
        this.entryMapper = entryMapper;
        this.dogService = dogService;
        this.registrationNumberService = registrationNumberService;
        this.showDayService = showDayService;
        this.importMapper = importMapper;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public EntryBreedDTO getEntryBreedDTO(int showDayId, int breedId) {
        // Racen slås op først: et ukendt breedId skal give "Racen findes ikke",
        // ikke "Ingen tilmeldinger".
        Breed breed = breedService.findById(breedId);
        List<Entry> entries = findByShowDayIdAndBreedId(showDayId, breedId);
        return entryMapper.toEntryBreedDTO(breed, entries);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entry> findByShowDayIdAndBreedId(int showDayId, int breedId) {
        List<Entry> entries = entryRepository.findByShowDay_IdAndDog_Breed_Id(showDayId, breedId);
        if (entries.isEmpty()) {
            throw new EntryNotFoundException("Der er ingen tilmeldinger for racen med id " + breedId + " på udstillingsdagen med id " + showDayId + ".");
        }
        return entries;
    }

    // ------------------------------------------------------------------ import-API

    @Override
    public ImportSummaryDTO importEntries(List<EntryImportRow> rows) {
        return ImportBatchRunner.run(rows, transactionTemplate, this::importEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportedEntryDTO> findImportedEntries(int showDayId) {
        showDayService.findShowDayById(showDayId); // 404, hvis dagen ikke findes
        return entryRepository.findByShowDay_IdOrderByIdAsc(showDayId).stream()
                .map(importMapper::toImportedEntryDTO)
                .toList();
    }

    /**
     * Én række: findes tilmeldingen (samme hund og dag, jf. unique-constraint på Entry),
     * opdateres klassen; ellers oprettes den. Samme række sendt to gange giver UNCHANGED.
     */
    ImportOutcome importEntry(EntryImportRow row) {
        if (row.showDayId() == null) {
            throw new ImportRowException("showDayId mangler.");
        }
        DogClass dogClass = parseDogClass(row.dogClass());
        Dog dog = resolveDog(row);
        ShowDay showDay = showDayService.findShowDayById(row.showDayId());
        checkAge(dog, dogClass, showDay.getShowDate());

        List<Entry> existing = entryRepository.findByDog_IdAndShowDay_Id(dog.getId(), showDay.getId());
        if (!existing.isEmpty()) {
            Entry entry = existing.getFirst();
            if (entry.getDogClass() == dogClass) {
                return ImportOutcome.UNCHANGED;
            }
            if (!entry.getDogShowings().isEmpty()) {
                throw new ImportRowException("Hunden " + dog.getId() + " er allerede placeret i kataloget i "
                        + entry.getDogClass() + ". Klassen kan ikke ændres via importen.");
            }
            entry.setDogClass(dogClass);
            entryRepository.save(entry);
            return ImportOutcome.UPDATED;
        }

        Entry entry = new Entry();
        entry.setDog(dog);
        entry.setShowDay(showDay);
        entry.setDogClass(dogClass);
        entry.setRegisteredAtDateTime(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        entryRepository.save(entry);
        return ImportOutcome.CREATED;
    }

    private Dog resolveDog(EntryImportRow row) {
        boolean hasRegNo = row.registrationNumber() != null && !row.registrationNumber().isBlank();
        if (row.dogId() == null && !hasRegNo) {
            throw new ImportRowException("Angiv dogId eller registrationNumber.");
        }
        Dog dog = row.dogId() != null
                ? dogService.getDogEntityById(row.dogId())
                : registrationNumberService.findDogByRegistrationNumber(row.registrationNumber());
        if (row.dogId() != null && hasRegNo) {
            Dog byRegNo = registrationNumberService.findDogByRegistrationNumber(row.registrationNumber());
            if (byRegNo.getId() != dog.getId()) {
                throw new ImportRowException("Registreringsnummer " + row.registrationNumber()
                        + " tilhører ikke hunden med id " + row.dogId() + ".");
            }
        }
        return dog;
    }

    private DogClass parseDogClass(String value) {
        if (value == null || value.isBlank()) {
            throw new ImportRowException("dogClass mangler.");
        }
        try {
            return DogClass.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ImportRowException("Ukendt dogClass '" + value + "'. Gyldige værdier: "
                    + Arrays.toString(DogClass.values()) + ".");
        }
    }

    /** Kun aldersdelen af adgangskravet, jf. DogClass.acceptsAge. Uden fødselsdato springes tjekket over. */
    private void checkAge(Dog dog, DogClass dogClass, LocalDate showDate) {
        if (dog.getBirthDate() == null || showDate == null) return;
        int ageMonths = (int) ChronoUnit.MONTHS.between(dog.getBirthDate(), showDate);
        if (!dogClass.acceptsAge(ageMonths)) {
            throw new ImportRowException("Hunden er " + ageMonths + " måneder på udstillingsdagen og kan ikke stille i "
                    + dogClass + ".");
        }
    }
}
