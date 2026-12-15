// ------------------------------------------------------------------
// Udleder vinderne af en race ud fra de hunde, der allerede er hentet.
// Bruges af både racesiden og ringsiden, så begge får samme regler.
// Forventer klasser på formen [{ dogClass, dogs: [{ classPlacement, sexPlacement, awards }] }]
// ------------------------------------------------------------------

// Baby og hvalp konkurrerer ikke i Bedste han/tæve (BIK)
const PUPPY_CLASSES = ['BABY', 'HVALP'];

// Præmier på raceniveau i den rækkefølge, de vises
const BREED_AWARDS = [
    { type: 'BIR', label: 'Bedst i Racen (BIR)' },
    { type: 'BIM', label: 'Bedst i Modsat Køn (BIM)' },
    { type: 'BEST_BABY_IN_BREED', label: 'Racens bedste baby' },
    { type: 'BEST_PUPPY_IN_BREED', label: 'Racens bedste hvalp' },
];

export const isClassWinner = (dog) => dog.classPlacement === 1;

// BIK 1-4 for ét køn, sorteret efter placering. Baby/hvalp tæller ikke med,
// selvom deres klassevinder kan have sexPlacement 1.
export function getSexWinners(classes = []) {
    return classes
        .filter(cls => !PUPPY_CLASSES.includes(cls.dogClass))
        .flatMap(cls => cls.dogs)
        .filter(dog => dog.sexPlacement >= 1 && dog.sexPlacement <= 4)
        .sort((a, b) => a.sexPlacement - b.sexPlacement);
}

// Racens vindere (BIR, BIM, bedste baby/hvalp) på tværs af begge køn.
// Præmier, der ikke er uddelt endnu, udelades.
export function getBreedWinners(classes = []) {
    const dogs = classes.flatMap(cls => cls.dogs);

    return BREED_AWARDS
        .map(({ type, label }) => ({
            type,
            label,
            dog: dogs.find(dog => (dog.awards ?? []).includes(type)) ?? null,
        }))
        .filter(winner => winner.dog);
}
