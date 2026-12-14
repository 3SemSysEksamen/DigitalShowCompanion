// ------------------------------------------------------------------
// Oversætter backendens RingDetailsDTO til det komponenterne skal bruge.
// Komponenterne (BreedSection, GroupBySex, ClassAccordion) kender IKKE
// til DTO-strukturen. Ændrer backend formatet, er det KUN denne fil.
// ------------------------------------------------------------------

// "10:03:00" -> "10:03"
export const formatTime = (time) => {
    if (!time) return null;
    if (time.includes('T')) return time.split('T')[1].slice(0, 5);
    return time.slice(0, 5);
};

// EntryDogDTO (fra ringen) -> fladt objekt til <DogRow />
export function toRingDogRow(dog) {
    console.log('[1. RAW]', dog.name, JSON.stringify(dog, null, 2));

    const judging = dog.judgings?.[0] ?? dog.judging ?? dog;
    const result = {
        id: dog.id ?? dog.dogId,
        catalogueNumber: dog.catalogueNumber,
        name: dog.name,
        grade: judging.grade ?? null,
        hasCk: Boolean(judging.hasCk || dog.hasCk),
        awards: dog.awards ?? [],
        critique: judging.critique ?? null,
        judgedAt: judging.judgedAt ?? null,
        plannedEntrance: formatTime(dog.plannedEntrance) ?? null,
    };

    console.log('[2. MAPPED]', result.name, { critique: result.critique });
    return result;
}

// Mapper en hel ring (fra RingDetailsPage) og beriger alle hunde
export function mapRingDetails(rawRing) {
    if (!rawRing) return null;

    // Vi antager at ring.breedsInRing er en liste af breeds med classes
    const mappedBreeds = (rawRing.breedsInRing ?? []).map(breed => {
        const mappedClasses = (breed.classes ?? []).map(ringClass => {
            return {
                ...ringClass,
                // Berig hver hund med den flade struktur
                dogs: (ringClass.dogs ?? []).map(toRingDogRow)
            };
        });

        return {
            ...breed,
            classes: mappedClasses
        };
    });

    return {
        ...rawRing,
        breedsInRing: mappedBreeds
    };
}