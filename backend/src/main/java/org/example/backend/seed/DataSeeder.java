package org.example.backend.seed;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Indlæser init-data ved opstart, når seed.enabled=true (sat i application-dev.properties).
 *
 * - Databasen er tom            -> seed.
 * - Databasen har data          -> intet sker, medmindre seed.reset=true (sletter ALT og seeder forfra).
 *
 * Eksempel på at "stå" en anden dag:  --seed.reset=true --seed.today=2026-12-06
 */
@Component
@ConditionalOnProperty(name = "seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    /** Børn før forældre, så FK'er ikke spænder ben. */
    private static final List<String> DELETE_ORDER = List.of(
            "Award", "Judging", "StaffAssignment", "DogShowing", "JudgingBlock", "Entry", "Ring",
            "Facility", "InfoPost", "ProgramItem", "ShowDay", "DogShow");
    private static final List<String> DELETE_ORDER_AFTER_JOIN_TABLES = List.of(
            "AppUser", "DogRegistrationNumber", "Dog", "Breeder", "Breed", "FCIGroup", "Staff",
            "VenueLocation", "Venue", "Organisation", "Address", "PostalCode", "Country");

    @PersistenceContext
    private EntityManager em;

    private final SeedProperties props;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate tx;

    public DataSeeder(SeedProperties props, PasswordEncoder passwordEncoder, PlatformTransactionManager txManager) {
        this.props = props;
        this.passwordEncoder = passwordEncoder;
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(String... args) {
        tx.executeWithoutResult(status -> {
            long breeds = em.createQuery("select count(b) from Breed b", Long.class).getSingleResult();
            if (breeds > 0 && !props.isReset()) {
                log.info("Seed springes over: databasen har allerede data (sæt seed.reset=true for at seede forfra).");
                return;
            }
            if (breeds > 0) {
                log.warn("seed.reset=true: sletter alle data før seed.");
                deleteAll();
            }
            new SeedRun(em, props, passwordEncoder.encode(props.getDevPassword())).run();
        });
    }

    private void deleteAll() {
        for (String entity : DELETE_ORDER) {
            em.createQuery("delete from " + entity).executeUpdate();
        }
        em.createNativeQuery("delete from dog_owner").executeUpdate();
        em.createNativeQuery("delete from dog_follow").executeUpdate();
        for (String entity : DELETE_ORDER_AFTER_JOIN_TABLES) {
            em.createQuery("delete from " + entity).executeUpdate();
        }
        em.flush();
        em.clear();
    }
}
