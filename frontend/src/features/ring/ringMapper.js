// Oversætter backendens RingDetailsDTO til det komponenterne skal bruge.
// Ændrer backend formatet, er det KUN denne fil.

// "10:03:00" -> "10:03"
export const formatTime = (time) => {
    if (!time) return null;
    if (time.includes('T')) return time.split('T')[1].slice(0, 5);
    return time.slice(0, 5);
};

// RingDogDTO har judging-felterne fladt på hunden (@JsonUnwrapped),
// men vi tåler også et indlejret judging-objekt.
const judgingOf = (dog) => dog.judgings?.[0] ?? dog.judging ?? dog;

export function toRingDogRow(dog) {
    const judging = judgingOf(dog);

    return {
        id: dog.id ?? dog.dogId,
        entryId: dog.entryId,
        catalogueNumber: dog.catalogueNumber,
        name: dog.name,
        absent: Boolean(dog.absent),                         // NEW
        grade: judging.grade ?? null,
        hasCk: Boolean(judging.hasCk || dog.hasCk),
        classPlacement: judging.classPlacement ?? null,      // NEW
        sexPlacement: judging.sexPlacement ?? null,          // NEW
        awards: judging.awards ?? dog.awards ?? [],
        critique: judging.critique ?? null,
        judgedAt: judging.judgedAt ?? null,
        plannedEntrance: formatTime(dog.plannedEntrance),
        actualEntrance: formatTime(dog.actualEntrance),      // NEW
    };
}

function mapClass(ringClass) {
    return {
        ...ringClass,
        dogs: (ringClass.dogs ?? []).map(toRingDogRow),
    };
}

function mapBreed(breed) {
    return {
        ...breed,
        classes: (breed.classes ?? []).map(mapClass),
    };
}

export function mapRingDetails(rawRing) {
    if (!rawRing) return null;

    return {
        ...rawRing,
        breedsInRing: (rawRing.breedsInRing ?? []).map(mapBreed),
    };
}