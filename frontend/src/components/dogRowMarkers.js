// Hvilke markeringer en DogRow viser afhænger af, hvor rækken står (#164 / review på #178):
//   CLASS = klassebedømmelsen: karakter, CK, certifikater og klasseplacering
//   SEX   = "Bedste han/tæve": kun BIK-placeringen
//   BREED = "BIR og BIM": kun BIR/BIM
// Kritikken er ikke en markering og vises derfor altid.
export const DOG_ROW_CONTEXT = {
    CLASS: 'class',
    SEX: 'sex',
    BREED: 'breed',
};

// Præmier på raceniveau – hører hjemme i BIR/BIM-accordion, ikke på klassen
const BREED_LEVEL_AWARDS = ['BIR', 'BIM', 'BEST_BABY_IN_BREED', 'BEST_PUPPY_IN_BREED'];
const BREED_BADGES = ['BIR', 'BIM'];

/**
 * Udvælger de markeringer, rækken skal vise i den givne kontekst.
 * Returnerer { grade, hasCk, awards, classPlacement, sexPlacement } – felter der ikke skal vises er tomme.
 */
export function getDogRowMarkers(dog, context = DOG_ROW_CONTEXT.CLASS) {
    const awards = (dog.awards ?? []).filter(a => a !== 'CK');
    const none = { grade: null, hasCk: false, awards: [], classPlacement: null, sexPlacement: null };

    if (context === DOG_ROW_CONTEXT.SEX) {
        return { ...none, sexPlacement: dog.sexPlacement ?? null };
    }
    if (context === DOG_ROW_CONTEXT.BREED) {
        return { ...none, awards: awards.filter(a => BREED_BADGES.includes(a)) };
    }
    return {
        ...none,
        grade: dog.grade ?? null,
        hasCk: Boolean(dog.hasCk),
        awards: awards.filter(a => !BREED_LEVEL_AWARDS.includes(a)),
        classPlacement: dog.classPlacement ?? null,
    };
}
