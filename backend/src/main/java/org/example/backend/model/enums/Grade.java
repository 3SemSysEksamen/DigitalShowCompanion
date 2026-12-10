package org.example.backend.model.enums;


/**
 * Kvalitetsbedømmelse. Farver og kortbilleder ligger i frontend, nøglen er name().
 *
 * Folderen: "Inden for hver klasse deltager hundene fra den bedste kvalitetsgruppe (Excellent)
 * i konkurrencebedømmelser ... Hvis der er færre end 4 hunde i den bedste kvalitetsgruppe,
 * medtages hundene fra næstbedste kvalitetsgruppe (Very Good) også."
 * For hvalpe peger pilen kun fra Særdeles lovende op til 1.-4. vinder.
 */
public enum Grade {

    // Hvalpeskala
    SAERDELES_LOVENDE(GradeScale.PUPPY, Competition.ALWAYS),
    LOVENDE          (GradeScale.PUPPY, Competition.NEVER),
    MINDRE_LOVENDE   (GradeScale.PUPPY, Competition.NEVER),

    // Voksenskala (junior til veteran)
    EXCELLENT        (GradeScale.ADULT, Competition.ALWAYS),
    VERY_GOOD        (GradeScale.ADULT, Competition.IF_FEWER_THAN_FOUR_PRIMARY),
    GOOD             (GradeScale.ADULT, Competition.NEVER),
    SUFFICIENT       (GradeScale.ADULT, Competition.NEVER),
    CANNOT_BE_JUDGED (GradeScale.ADULT, Competition.NEVER),
    DISQUALIFIED     (GradeScale.ADULT, Competition.NEVER);

    /** Om hunde med denne karakter må deltage i klassens konkurrencebedømmelse (1.-4. vinder). */
    public enum Competition { ALWAYS, IF_FEWER_THAN_FOUR_PRIMARY, NEVER }

    private final GradeScale scale;
    private final Competition competition;

    Grade(GradeScale scale, Competition competition) {
        this.scale = scale;
        this.competition = competition;
    }

    public GradeScale scale() { return scale; }

    public boolean validFor(DogClass dogClass) {
        return dogClass.scale() == scale;
    }

    /**
     * @param primaryCountInClass antal hunde i samme klasse/køn med den "bedste" karakter
     *                            (Excellent). Kræver opslag på tværs af hunde, så servicen tæller.
     */
    public boolean mayCompete(int primaryCountInClass) {
        return switch (competition) {
            case ALWAYS -> true;
            case IF_FEWER_THAN_FOUR_PRIMARY -> primaryCountInClass < 4;
            case NEVER -> false;
        };
    }

    /** "Hunden kan kun opnå CK, hvis den forinden har fået tildelt Excellent." */
    public boolean allowsCk() {
        return this == EXCELLENT;
    }
}
