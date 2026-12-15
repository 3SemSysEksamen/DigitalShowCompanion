// ------------------------------------------------------------------
// Oversætter backendens EntryBreedDTO til det komponenterne skal bruge.
// Komponenterne kender IKKE til DTO-strukturen (judgings[], dogShowingDTOList[] osv.)
// -> ændrer backend formatet, er det kun denne fil der skal rettes.
// ------------------------------------------------------------------

// Samme rækkefølge som DogClass-enum i backend
const CLASS_ORDER = ['BABY', 'HVALP', 'JUNIOR', 'MELLEM', 'AABEN', 'BRUGS', 'CHAMPION', 'VETERAN'];

export const CLASS_LABELS = {
    BABY: 'Babyklasse',
    HVALP: 'Hvalpeklasse',
    JUNIOR: 'Juniorklasse',
    MELLEM: 'Mellemklasse',
    AABEN: 'Åbenklasse',
    BRUGS: 'Brugsklasse',
    CHAMPION: 'Championklasse',
    VETERAN: 'Veteranklasse',
};

export const SEX_LABELS = { M: 'Hanner', F: 'Tæver' };

// Grade-enum -> kort label til badgen (EX, VG ...)
const GRADE_SHORT = {
    EXCELLENT: 'EX',
    VERY_GOOD: 'VG',
    GOOD: 'G',
    SUFFICIENT: 'S',
    CANNOT_BE_JUDGED: 'KIB',
    DISQUALIFIED: 'D',
    SAERDELES_LOVENDE: 'SL',
    LOVENDE: 'L',
    MINDRE_LOVENDE: 'ML',
};

// "10:03:00" -> "10:03"
export const formatTime = (time) => (time ? time.slice(0, 5) : null);

// EntryDogDTO -> fladt objekt til <DogEntryRow />
export function toDogRow(dog) {
    const judging = dog.judgings?.[0] ?? null;          // tom liste = ikke bedømt
    const showing = dog.dogShowingDTOList?.[0] ?? null;

    return {
        id: dog.id,
        catalogueNumber: dog.catalogueNumber,
        name: dog.name,
        grade: judging?.grade ?? null,
        gradeLabel: judging?.grade ? (GRADE_SHORT[judging.grade] ?? judging.grade) : null,
        hasCk: judging?.hasCk ?? false,
        classPlacement: judging?.classPlacement ?? null,
        sexPlacement: judging?.sexPlacement ?? null,
        awards: judging?.awards ?? [],
        critique: judging?.critique ?? null,
        judgedAt: judging?.judgedAt ?? null,
        plannedEntrance: formatTime(showing?.plannedEntrance),
    };
}

// classesInBreed[] -> [{ sex: 'M', classes: [...] }, { sex: 'F', classes: [...] }]
// Hundene i klasserne er allerede oversat med toDogRow.
export function groupClassesBySex(classesInBreed = []) {
    const sorted = [...classesInBreed]
        .sort((a, b) => CLASS_ORDER.indexOf(a.dogClass) - CLASS_ORDER.indexOf(b.dogClass))
        .map(cls => ({ ...cls, dogs: (cls.dogs ?? []).map(toDogRow) }));

    return ['M', 'F']
        .map(sex => ({ sex, classes: sorted.filter(c => c.sex === sex) }))
        .filter(group => group.classes.length > 0);
}

// Ring + starttid til headeren: tages fra den tidligste planlagte indgang i racen
export function getBreedMeta(classesInBreed = []) {
    const showings = classesInBreed
        .flatMap(c => c.dogs)
        .flatMap(d => d.dogShowingDTOList ?? [])
        .filter(s => s.plannedEntrance);

    if (showings.length === 0) return { ringName: null, plannedStart: null };

    // "HH:MM:SS"-strenge kan sammenlignes alfabetisk
    const first = showings.reduce((min, s) => (s.plannedEntrance < min.plannedEntrance ? s : min));
    return { ringName: first.ringName, plannedStart: formatTime(first.plannedEntrance) };
}
