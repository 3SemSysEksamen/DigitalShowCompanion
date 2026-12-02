package org.example.backend.model.enums;


import org.example.backend.service.judging.JudgingFacts;

/**
 * Præmier/kort/rosetter ud over karakter og placering.
 * Placering i klassen og i BIK ligger som TINYINT på Judging (classPlacement, sexPlacement)
 * og er derfor ikke med her. CK ligger som Judging.hasCk.
 *
 * Hver konstant kender sine egne betingelser, så længe de kan afgøres ud fra ÉN hunds bedømmelse.
 * Regler på tværs af hunde (kun ét CAC pr. køn pr. race, BIM af modsat køn af BIR) hører til i
 * JudgingService, fordi de kræver opslag.
 *
 * Udskudt (jf. ERD "Stadig udskudt"): BIG, BIS, Dagens bedste baby/hvalp/veteran,
 * Racens bedste veteran, HP (avls- og opdrætsklasser).
 */
public enum AwardType {

    // ---------- Klasseniveau ----------
    /** Til den bedst placerede junior med CK, som ikke allerede er juniorchampion. */
    JUNIOR_CERT(Level.CLASS) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.dogClass() == DogClass.JUNIOR && f.hasCk();
            // + ikke allerede juniorchampion: titler er udskudt, tjekkes i servicen når de findes
        }
    },
    JUNIOR_RES_CERT(Level.CLASS) {
        @Override public boolean allowedFor(JudgingFacts f) { return JUNIOR_CERT.allowedFor(f); }
    },
    /** Til den bedst placerede veteran med CK, som ikke allerede er veteranchampion. */
    VETERAN_CERT(Level.CLASS) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.dogClass() == DogClass.VETERAN && f.hasCk();
        }
    },
    VETERAN_RES_CERT(Level.CLASS) {
        @Override public boolean allowedFor(JudgingFacts f) { return VETERAN_CERT.allowedFor(f); }
    },

    // ---------- Bedst i køn (BIK) ----------
    /**
     * Uddeles i BIK. "Kun hunde, der har fået CK, kan deltage i BIK."
     * Note A (racekrav, DKCH/fuldcertet) afhænger af hundens titler og racen og tjekkes i servicen.
     * Bemærk: kræver CK, ikke sexPlacement 1-4. Er de fire placerede fx alle DKCH, går CAC
     * videre til den højst placerede certifikatberettigede hund.
     */
    CAC(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return !f.dogClass().isPuppy() && f.hasCk();
        }
    },
    RES_CAC(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) { return CAC.allowedFor(f); }
    },
    /** Kun internationale udstillinger. Kun mellem-, åben-, brugshunde- og championklasse (Note B). */
    CACIB(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.showType() == ShowType.INTERNATIONAL_CACIB
                    && f.dogClass().cacibEligible()
                    && f.hasCk();
        }
    },
    RES_CACIB(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) { return CACIB.allowedFor(f); }
    },
    /**
     * Kun nordiske udstillinger, "hvor de erstatter CACIB".
     * ANTAGELSE: samme klasser som CACIB. Folderen siger det ikke direkte, så spørg Munthe.
     */
    NORDIC_CERT(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.showType() == ShowType.NORDIC_CAC
                    && f.dogClass().cacibEligible()
                    && f.hasCk();
        }
    },
    NORDIC_RES_CERT(Level.SEX) {
        @Override public boolean allowedFor(JudgingFacts f) { return NORDIC_CERT.allowedFor(f); }
    },

    // ---------- Raceniveau ----------
    /** "BIK 1. vinder fra henholdsvis hanner og tæver konkurrerer om at blive BIR og BIM." */
    BIR(Level.BREED) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return !f.dogClass().isPuppy() && Integer.valueOf(1).equals(f.sexPlacement());
        }
    },
    BIM(Level.BREED) {
        @Override public boolean allowedFor(JudgingFacts f) { return BIR.allowedFor(f); }
    },
    /** "BIK 1. vinder fra henholdsvis hanner og tæver konkurrerer om at blive Bedste Baby i Racen." */
    BEST_BABY_IN_BREED(Level.BREED) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.dogClass() == DogClass.BABY && Integer.valueOf(1).equals(f.sexPlacement());
        }
    },
    BEST_PUPPY_IN_BREED(Level.BREED) {
        @Override public boolean allowedFor(JudgingFacts f) {
            return f.dogClass() == DogClass.HVALP && Integer.valueOf(1).equals(f.sexPlacement());
        }
    };

    /** Hvor i bedømmelsesforløbet præmien uddeles. Bruges også til gruppering i resultat-UI'et. */
    public enum Level { CLASS, SEX, BREED }

    private final Level level;

    AwardType(Level level) { this.level = level; }

    public Level level() { return level; }

    /** Kan denne præmie overhovedet gives til en hund med disse bedømmelsesdata? */
    public abstract boolean allowedFor(JudgingFacts facts);

    /**
     * Præmier, én hund ikke kan have samtidig (fx CAC og RES_CAC, BIR og BIM).
     * Implementeret som switch, fordi enum-konstanter ikke kan referere til senere konstanter i
     * konstruktøren (illegal forward reference).
     */
    public AwardType exclusiveWith() {
        return switch (this) {
            case JUNIOR_CERT -> JUNIOR_RES_CERT;     case JUNIOR_RES_CERT -> JUNIOR_CERT;
            case VETERAN_CERT -> VETERAN_RES_CERT;   case VETERAN_RES_CERT -> VETERAN_CERT;
            case CAC -> RES_CAC;                     case RES_CAC -> CAC;
            case CACIB -> RES_CACIB;                 case RES_CACIB -> CACIB;
            case NORDIC_CERT -> NORDIC_RES_CERT;     case NORDIC_RES_CERT -> NORDIC_CERT;
            case BIR -> BIM;                         case BIM -> BIR;
            case BEST_BABY_IN_BREED, BEST_PUPPY_IN_BREED -> null;
        };
    }
}