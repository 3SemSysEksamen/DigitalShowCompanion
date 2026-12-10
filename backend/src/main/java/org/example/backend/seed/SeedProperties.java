package org.example.backend.seed;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Parametre til init-data. Sættes i application-dev.properties (eller som env/CLI, fx --seed.today=2026-12-06).
 *
 * seed.history-from  Udstillinger før denne dato oprettes slet ikke.
 * seed.today         "Dagen vi står på". Før: fulde resultater. Samme dag: katalog uden resultater.
 *                    Efter: kun praktisk info (og tilmeldinger uden katalognummer, hvis showet er < 14 dage væk).
 */
@Component
public class SeedProperties {

    @Value("${seed.enabled:false}")
    private boolean enabled;

    @Value("${seed.reset:false}")
    private boolean reset;

    @Value("${seed.history-from:2026-11-01}")
    private LocalDate historyFrom;

    @Value("${seed.today:2026-12-05}")
    private LocalDate today;

    @Value("${seed.random-seed:42}")
    private long randomSeed;

    @Value("${seed.max-dogs-per-show:500}")
    private int maxDogsPerShow;

    @Value("${seed.dev-password:dkk1234}")
    private String devPassword;

    public boolean isEnabled() { return enabled; }
    public boolean isReset() { return reset; }
    public LocalDate getHistoryFrom() { return historyFrom; }
    public LocalDate getToday() { return today; }
    public long getRandomSeed() { return randomSeed; }
    public int getMaxDogsPerShow() { return maxDogsPerShow; }
    public String getDevPassword() { return devPassword; }
}
