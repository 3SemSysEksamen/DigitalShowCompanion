// ------------------------------------------------------------------
// Fixtures til StyleGuide - i BACKENDENS rigtige DTO-form.

// Flyttes herind mhb. på at mocks udelukkende er til vores kitchen sink,
// og til tests. Det var lidt nemmere at starte forfra og dumpe det i samme.
// Formerne svarer til:
// RingListItemDTO, RingDetailsDTO (+ RingBreedDTO,
// RingClassDTO, RingDogDTO), GroupViewDTO/BreedViewDTO, EntryBreedDTO
// og FollowedDogDTO.
// ------------------------------------------------------------------

const location = (id, name) => ({
    ringLocationId: id,
    ringLocationName: name,
    venueId: 1,
    venueName: 'Hal-komplekset',
    venueAddress: null,
});

// ---------- Ring list (RingListItemDTO[]) ----------

export const ringListItems = [
    {
        ringId: 7, ringName: 'Ring 1', location: location(1, 'Hal J'), plannedStart: '10:00:00',
        breedNames: ['Australian Shepherd', 'Bearded Collie'],
    },
    {
        ringId: 8, ringName: 'Ring 2', location: location(2, 'Hal K'), plannedStart: '10:00:00',
        breedNames: ['Miniature American Shepherd', 'Langhåret Gravhund'],
    },
    {
        ringId: 10, ringName: 'Ring 4', location: location(3, 'Hal M'), plannedStart: '12:00:00',
        breedNames: ['Dalmatiner', 'Drever', 'Schiller Støver', 'Golden Retriever'],
    },
];

// ---------- Ring details (RingDetailsDTO) ----------

const NOT_JUDGED = {
    grade: null, awards: [], classPlacement: null, hasCk: false,
    sexPlacement: null, critique: null, judgedAt: null,
};

// RingDogDTO er "fladt": judging-felterne ligger direkte på hunden (@JsonUnwrapped)
const ringDog = (dogId, catalogueNumber, judging = NOT_JUDGED) => ({
    dogId,
    name: 'Kennelmarke Stambognavn',
    catalogueNumber,
    plannedEntrance: '12:00:00',
    actualEntrance: null,
    ...judging,
});
// Add this near your EXCELLENT_CK mock:
const VERY_PROMISING = {
    grade: 'SAERDELES_LOVENDE',
    awards: [],
    classPlacement: 1,
    hasCk: false,
    sexPlacement: 1,
    critique: 'Meget lovende baby.',
    judgedAt: '2026-11-07T11:10:00Z'
};

const EXCELLENT_CK = {
    grade: 'EXCELLENT', awards: ['CK'], classPlacement: 1, hasCk: true,
    sexPlacement: 1, critique: 'Flot type og bevægelse.', judgedAt: '2026-11-07T11:10:00Z',
};

const VERY_GOOD = {
    grade: 'VERY_GOOD', awards: [], classPlacement: 2, hasCk: false,
    sexPlacement: null, critique: null, judgedAt: '2026-11-07T11:14:00Z',
};

export const ringDetails = {
    id: 10,
    ringName: 'Ring 4',
    location: location(3, 'Hal M'),
    judgesInRing: [{ name: 'Jane Doe' }, { name: 'John Smith' }],
    plannedStart: '12:00:00',
    breedsInRing: [
        {
            breedName: 'Lancashire Heeler',
            classes: [
                {
                    dogClass: 'BABY', sex: 'M', plannedStart: '12:00:00',
                    dogs: [ringDog(101, 811, VERY_PROMISING), ringDog(102, 812, VERY_GOOD), ringDog(103, 813)],
                },
                { dogClass: 'JUNIOR', sex: 'M', plannedStart: '12:30:00', dogs: [] },
                {
                    dogClass: 'BABY', sex: 'F', plannedStart: '12:45:00',
                    dogs: [ringDog(104, null)], // mangler kataloguenummer
                },
            ],
        },

        {
            breedName: 'Welsh Corgi Cardigan',
            classes: [
                { dogClass: 'AABEN', sex: 'F', plannedStart: '13:30:00', dogs: [ringDog(105, 821)] },
            ],
        },
    ],
    estimatesByEntryId: {
        // Hund 101 (Cat 811) er på tid
        101: {
            baselineStart: 0,
            estimatedStart: 0,          // 0 ms forsinkelse
            plannedDuration: 180000
        },
        // Hund 102 (Cat 812)
        102: {
            baselineStart: 180000,
            estimatedStart: 180000,
            plannedDuration: 180000
        },
        // Hund 103 (Cat 813) er 15 minutter forsinket (900.000 ms)
        103: {
            baselineStart: 360000,
            estimatedStart: 900000,
            plannedDuration: 180000
        }
    }
};

// ---------- Groups (GroupViewDTO[]) ----------

export const groups = [
    {
        groupNumber: 1,
        groupName: 'Hyrde- og kvæghunde',
        breeds: [
            { id: 1, name: 'Australian Cattle Dog', imageUrl: null, rings: ['Ring 1', 'Ring 4'] },
            { id: 2, name: 'Australian Shepherd', imageUrl: null, rings: ['Ring 4', 'Ring 12'] },
            { id: 3, name: 'Border Collie', imageUrl: null, rings: ['Ring 2'] },
        ],
    },
    {
        groupNumber: 2,
        groupName: 'Pinscher, Schnauzer, Molosser og Sennenhunde',
        breeds: [
            { id: 6, name: 'Dobermann', imageUrl: null, rings: ['Ring 3'] },
            { id: 7, name: 'Rottweiler', imageUrl: null, rings: ['Ring 3'] },
        ],
    },
];

// ---------- Breed entry (EntryBreedDTO) ----------
// Klasserne står med vilje i forkert rækkefølge: mapperen skal sortere dem.

const entryDog = (id, catalogueNumber, judging, plannedEntrance = '10:03:00') => ({
    id,
    catalogueNumber,
    name: 'Kennelmarke Stambognavn',
    judgings: judging ? [judging] : [],
    dogShowingDTOList: [{ plannedEntrance, ringName: 'Ring 4' }],
});

export const breedEntry = {
    name: 'Lancashire Heeler',
    imageUrl: null,
    classesInBreed: [
        { dogClass: 'JUNIOR', sex: 'F', dogs: [entryDog(203, 823, null, '10:20:00')] },
        { dogClass: 'BABY', sex: 'M', dogs: [entryDog(201, 811, EXCELLENT_CK), entryDog(202, 812, null)] },
        { dogClass: 'AABEN', sex: 'M', dogs: [] },
    ],
};

// ---------- Followed dogs (FollowedDogDTO[]) ----------

export const followedDogs = [
    {
        id: 1, name: 'Kennelmarke Stambognavn', nickname: 'Fenris', sex: 'M',
        breed: 'Lancashire Heeler', imageUrl: null,
        entry: { catalogueNumber: 811, dogClass: 'BABY', ringName: 'Ring 4', judged: true, awards: ['CK', 'BEST_OF_BREED'] },
    },
    {
        id: 2, name: 'Anden Hund', nickname: null, sex: 'F',
        breed: 'Welsh Corgi Cardigan', imageUrl: null,
        entry: { catalogueNumber: 821, dogClass: 'AABEN', ringName: 'Ring 4', judged: false, awards: [] },
    },
    {
        id: 3, name: 'Tredje Hund', nickname: 'Tre', sex: 'F',
        breed: 'Border Collie', imageUrl: null,
        entry: null, // ikke tilmeldt noget lige nu
    },
];


// ---------- Dog page (Context View) ----------
// Matcher DogDTO med 'show' scoping (kun denne dags resultater)
export const dogProfileShowView = {
    id: 2,
    name: 'Kennelmarke Stambognavn',
    nickname: 'Fenris',
    birthDate: '2024-03-12',
    Sex: 'M',
    breed: 'Lancashire Heeler',
    picture: null,
    imageUrl: null,
    breeder: { phone: null, link: null }, // Udfyldes af fallback i komponenten
    judgings: [
        { grade: 'EXCELLENT', critique: 'Flot type og bevægelse.', judgedAt: '2026-11-07T11:10:00Z', hasCk: true },
        { grade: 'CK', critique: null, judgedAt: '2026-11-07T11:10:00Z', hasCk: true },
        null, // Bekræfter null-tolerance
    ],
    dogShowingDTOList: [
        { ringName: 'Ring 4', plannedEntrance: '12:00:00' },
    ],
};

// ---------- Dog page (Global History View) ----------
// Matcher DogDTO fra det nye endpoint (alle bedømmelser)
// Inkluderer de felter vi bad backend om at tilføje (showName, judgeName)
export const dogProfileHistoryView = {
    id: 2,
    name: 'Kennelmarke Stambognavn',
    nickname: 'Fenris',
    birthDate: '2024-03-12',
    Sex: 'M',
    breed: 'Lancashire Heeler',
    picture: null,
    imageUrl: null,
    breeder: { phone: '12 34 56 78', link: 'https://opdraetter.dk' }, // Rigtige data
    dogShowingDTOList: [], // Ingen kommende (denne hund er færdigbedømt)
    judgings: [
        // 2026 Show
        {
            grade: 'EXCELLENT', critique: 'Fremragende helhed.', judgedAt: '2026-11-07T11:10:00Z', hasCk: true,
            showDayId: 7, showName: 'Herning 2026', showDate: '2026-11-07', judgeName: 'Jane Doe', ringName: 'Ring 4'
        },
        {
            grade: 'CK', critique: null, judgedAt: '2026-11-07T11:10:00Z', hasCk: true,
            showDayId: 7, showName: 'Herning 2026', showDate: '2026-11-07', judgeName: 'Jane Doe', ringName: 'Ring 4'
        },
        // 2025 Show
        {
            grade: 'VERY_GOOD', critique: 'Lidt kort i skridtet.', judgedAt: '2025-06-15T08:30:00Z', hasCk: false,
            showDayId: 3, showName: 'Vejle 2025', showDate: '2025-06-15', judgeName: 'John Smith', ringName: 'Ring 2'
        },
        // 2024 Show
        {
            grade: 'GOOD', critique: 'Ung og lovende.', judgedAt: '2024-08-20T09:00:00Z', hasCk: false,
            showDayId: 1, showName: 'Roskilde 2024', showDate: '2024-08-20', judgeName: 'Anna Jensen', ringName: 'Ring 1'
        }
    ],
};