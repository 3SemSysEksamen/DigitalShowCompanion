// ------------------------------------------------------------------
// Oversætter backendens EntryBreedDTO til det komponenterne skal bruge.
// Komponenterne kender IKKE til DTO-strukturen (judgings[], dogShowingDTOList[] osv.)
// -> ændrer backend formatet, er det kun denne fil der skal rettes.
// ------------------------------------------------------------------

import { toRingDogRow } from '../ring/ringMapper';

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

// "10:03:00" -> "10:03"
export const formatTime = (time) => (time ? time.slice(0, 5) : null);

// EntryDogDTO -> samme rækkeobjekt som ringsiden (toRingDogRow), så DogRow viser
// placering, præmier, karakter og tid ens begge steder (review på #177).
// Fremvisningen giver tider, fravær og den ring, tidsestimatet skal slås op i.
export function toDogRow(dog) {
    const showing = dog.dogShowingDTOList?.[0] ?? null;

    return {
        ...toRingDogRow({
            ...dog,
            absent: showing?.absent ?? false,
            plannedEntrance: showing?.plannedEntrance ?? null,
            actualEntrance: showing?.actualEntrance ?? null,
        }),
        ringId: showing?.ringId ?? null,
        ringStart: showing?.ringStart ?? null,
    };
}

// Alle ringe racen bedømmes i (som regel én, men en race kan være delt over flere ringe)
export function getBreedRingIds(classesInBreed = []) {
    const ids = classesInBreed
        .flatMap(c => c.dogs ?? [])
        .flatMap(d => d.dogShowingDTOList ?? [])
        .map(s => s.ringId)
        .filter(id => id != null);
    return [...new Set(ids)];
}

// classesInBreed[] -> [{ sex: 'M', classes: [...] }, { sex: 'F', classes: [...] }]
export function groupClassesBySex(classesInBreed = []) {
    const sorted = [...classesInBreed].sort(
        (a, b) => CLASS_ORDER.indexOf(a.dogClass) - CLASS_ORDER.indexOf(b.dogClass)
    );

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
