package org.example.backend.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * "I dag" for appen, ét sted i stedet for spredt rundt i koden.
 * <p>
 * Hardcodet til seed-datoen (5. december 2026), så "kommende udstillinger" og fulgte
 * hunde passer med testdataene. Skal den rigtige dato bruges, ændres det kun her.
 */

@Component
public class TodayProvider {
    private final LocalDate today;

    public TodayProvider(@Value("${app.today:}") String override) {
        this.today = override.isBlank() ? LocalDate.now() : LocalDate.parse(override);
    }

    public LocalDate today() {
        return today;
    }
}
