package org.example.backend.model.enums;


/**
 * Udstillingsklasser jf. DKK's folder "Sådan foregår bedømmelserne på en DKK-udstilling".
 *
 * Deklarationsrækkefølgen ER bedømmelsesrækkefølgen (baby før hvalp før junior ...),
 * så Comparator.naturalOrder() kan bruges til køen. Det er sikkert, fordi værdien
 * gemmes som STRING i databasen og ordinal() aldrig bliver persisteret.
 */
public enum DogClass {

    //        skala              min  max   CACIB-berettiget
    BABY     (GradeScale.PUPPY,   3,    6,   false),  // uofficiel klasse
    HVALP    (GradeScale.PUPPY,   6,    9,   false),  // uofficiel klasse
    JUNIOR   (GradeScale.ADULT,   9,   18,   false),  // "konkurrerer ikke om CACIB"
    MELLEM   (GradeScale.ADULT,  15,   24,   true),
    AABEN    (GradeScale.ADULT,  15, null,   true),
    BRUGS    (GradeScale.ADULT,  15, null,   true),   // + bestået brugsprøve (racespecifik)
    CHAMPION (GradeScale.ADULT,  15, null,   true),   // + national/international championtitel
    VETERAN  (GradeScale.ADULT,  96, null,   false);  // over 8 år, "kan ikke tildeles CACIB"

    private final GradeScale scale;
    private final int minAgeMonths;
    private final Integer maxAgeMonths; // null = ingen øvre grænse
    private final boolean cacibEligible;

    DogClass(GradeScale scale, int minAgeMonths, Integer maxAgeMonths, boolean cacibEligible) {
        this.scale = scale;
        this.minAgeMonths = minAgeMonths;
        this.maxAgeMonths = maxAgeMonths;
        this.cacibEligible = cacibEligible;
    }

    public GradeScale scale()      { return scale; }
    public boolean isPuppy()       { return scale == GradeScale.PUPPY; }
    public boolean cacibEligible() { return cacibEligible; }

    /**
     * Kun aldersdelen af adgangskravet. Brugsprøve og championtitel tjekkes i EntryService.
     * TODO: tjek mod udstillingsreglementet om grænserne er inklusive ("fyldt 9 mdr." osv.).
     */
    public boolean acceptsAge(int ageMonths) {
        return ageMonths >= minAgeMonths && (maxAgeMonths == null || ageMonths < maxAgeMonths);
    }
}
