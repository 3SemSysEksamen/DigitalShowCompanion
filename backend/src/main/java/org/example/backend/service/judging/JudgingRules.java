package org.example.backend.service.judging;


import org.example.backend.model.enums.AwardType;
import org.example.backend.model.enums.Grade;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validerer én bedømmelse mod bedømmelsesforløbet. Ren logik uden afhængigheder:
 * JudgingService kalder validate(...) før save og kaster en 400 med listen, hvis den ikke er tom.
 *
 * Regler på tværs af hunde ligger IKKE her, fordi de kræver repository-opslag:
 *  - kun ét CAC/CACIB/... pr. køn pr. race pr. dag
 *  - BIM skal være af modsat køn af BIR
 *  - samme classPlacement må ikke gives to gange i samme klasse/køn
 */
public final class JudgingRules {

    private JudgingRules() {}

    /**
     * @param excellentCountInClass antal hunde med Excellent (hvalpe: Særdeles lovende)
     *                              i samme race/klasse/køn. Afgør om Very Good må konkurrere.
     */
    public static List<String> validate(JudgingFacts f, Set<AwardType> awardTypes, int excellentCountInClass) {
        List<String> errors = new ArrayList<>();
        Grade grade = f.grade();

        // 1. Rigtig skala for klassen
        if (!grade.validFor(f.dogClass())) {
            errors.add(grade + " kan ikke gives i " + f.dogClass());
        }

        // 2. CK kræver Excellent (og findes ikke på hvalpeskalaen)
        if (f.hasCk() && !grade.allowsCk()) {
            errors.add("CK kræver EXCELLENT, hunden har " + grade);
        }

        // 3. Placering i klassen kræver en karakter, der må konkurrere
        if (f.classPlacement() != null) {
            if (f.classPlacement() < 1) {
                errors.add("classPlacement skal være >= 1");
            }
            if (!grade.mayCompete(excellentCountInClass)) {
                errors.add(grade + " kan ikke placeres (Excellent i klassen: " + excellentCountInClass + ")");
            }
        }

        // 4. Placering i BIK: 1-4. Voksne kræver CK, hvalpe kræver 1. vinder i klassen
        if (f.sexPlacement() != null) {
            if (f.sexPlacement() < 1 || f.sexPlacement() > 4) {
                errors.add("sexPlacement skal være 1-4");
            }
            if (f.dogClass().isPuppy()) {
                if (!Integer.valueOf(1).equals(f.classPlacement())) {
                    errors.add("Kun 1. vinder i baby-/hvalpeklassen går videre til BIK");
                }
            } else if (!f.hasCk()) {
                errors.add("Kun hunde med CK kan deltage i BIK");
            }
        }

        // 5. Hver præmie kender sine egne betingelser
        for (AwardType awardType : awardTypes) {
            if (!awardType.allowedFor(f)) {
                errors.add(awardType + " kan ikke gives til denne bedømmelse");
            }
            AwardType other = awardType.exclusiveWith();
            if (other != null && awardTypes.contains(other) && awardType.ordinal() < other.ordinal()) {
                errors.add(awardType + " og " + other + " kan ikke gives til samme hund");
            }
        }

        return errors;
    }
}
