
export const mockRingOverview = {
    ringName: "Ring 4",
    ringLocation: "Hal A",
    plannedStart: "12:00",
    judgesInRing: [{ name: "Jane Doe", country: "DK" }],
    breedsInRing: [
        {
            breedName: "Lancashire Heeler",
            classes: [
                // --- HANNER ---
                {
                    className: "BABY",
                    plannedStart: "12:00",
                    sex: "M",
                    dogs: [
                        { dogId: 101, name: "Kennelmarke + stambognavn", catalogueNumber: 811, grade: "EXCELLENT", awards: ["CK"], classPlacement: 1, hasCk: true, sexPlacement: 1, critique: "Kritik", judgedAt: "2026-11-07T09:00:00", plannedEntrance: "12:00", actualEntrance: "12:02" },
                        { dogId: 102, name: "Kennelmarke + stambognavn", catalogueNumber: 812, grade: "VERY_GOOD", awards: [], classPlacement: 2, hasCk: false, sexPlacement: null, critique: "Kritik", judgedAt: "2026-11-07T09:05:00", plannedEntrance: "12:00", actualEntrance: "12:02" },
                        { dogId: 103, name: "Kennelmarke + stambognavn", catalogueNumber: 813, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:00", actualEntrance: null },
                        { dogId: 104, name: "Kennelmarke + stambognavn", catalogueNumber: 814, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:00", actualEntrance: null }
                    ]
                },
                {
                    className: "HVALP",
                    plannedStart: "12:15",
                    sex: "M",
                    dogs: [
                        { dogId: 105, name: "Kennelmarke + stambognavn", catalogueNumber: 820, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:15", actualEntrance: null },
                        { dogId: 106, name: "Kennelmarke + stambognavn", catalogueNumber: 821, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:15", actualEntrance: null },
                        { dogId: 107, name: "Kennelmarke + stambognavn", catalogueNumber: 822, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:15", actualEntrance: null },
                        { dogId: 108, name: "Kennelmarke + stambognavn", catalogueNumber: 823, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:15", actualEntrance: null },
                        { dogId: 109, name: "Kennelmarke + stambognavn", catalogueNumber: 824, grade: null, awards: [], classPlacement: null, hasCk: false, sexPlacement: null, critique: null, judgedAt: null, plannedEntrance: "12:15", actualEntrance: null }
                    ]
                },
                { className: "JUNIOR", plannedStart: "12:30", sex: "M", dogs: [] },
                { className: "AABEN", plannedStart: "12:45", sex: "M", dogs: [] },
                { className: "MELLEM", plannedStart: "13:00", sex: "M", dogs: [] },
                { className: "CHAMPION", plannedStart: "13:15", sex: "M", dogs: [] },
                { className: "VETERAN", plannedStart: "13:30", sex: "M", dogs: [] },

                // --- TÆVER ---
                { className: "JUNIOR", plannedStart: "14:00", sex: "F", dogs: [] },
                { className: "AABEN", plannedStart: "14:15", sex: "F", dogs: [] },
                { className: "MELLEM", plannedStart: "14:30", sex: "F", dogs: [] },
                { className: "CHAMPION", plannedStart: "14:45", sex: "F", dogs: [] },
                { className: "VETERAN", plannedStart: "15:00", sex: "F", dogs: [] }
            ]
        },
        {
            breedName: "Labrador Retriever",
            classes: [
                { className: "JUNIOR", plannedStart: "15:15", sex: "M", dogs: [] },
                { className: "AABEN", plannedStart: "15:30", sex: "M", dogs: [] },
                { className: "MELLEM", plannedStart: "15:45", sex: "M", dogs: [] },
                { className: "CHAMPION", plannedStart: "16:00", sex: "M", dogs: [] },
                { className: "VETERAN", plannedStart: "16:15", sex: "M", dogs: [] }
            ]
        }
    ]
};


// Standardklasser til de øvrige ringe
const mockClassNames = [
    "BABY",
    "HVALP",
    "JUNIOR",
    "AABEN",
    "MELLEM",
    "CHAMPION",
    "VETERAN"
];

// Opret mock-data for en ring
function createMockRingOverview(ringName, ringLocation, breedNames) {
    const breedsInRing = [];

    for (const breedName of breedNames) {
        const classes = [];

        for (const sex of ["M", "F"]) {
            for (const className of mockClassNames) {
                classes.push({
                    className: className,
                    plannedStart: null,
                    sex: sex,
                    dogs: []
                });
            }
        }

        breedsInRing.push({
            breedName: breedName,
            classes: classes
        });
    }

    return {
        ringName: ringName,
        ringLocation: ringLocation,
        plannedStart: "10:00",
        judgesInRing: [],
        breedsInRing: breedsInRing
    };
}

// Alle ringes mock-data koblet til deres ringId
export const mockRingOverviews = {
    // Ring 1
    7: createMockRingOverview(
        "Ring 1",
        "Hal J",
        [
            "Australian Shepherd",
            "Bearded Collie"
        ]
    ),

    // Ring 2
    8: createMockRingOverview(
        "Ring 2",
        "Hal K",
        [
            "Miniature American Shepherd",
            "Langhåret Gravhund"
        ]
    ),

    // Ring 3
    9: createMockRingOverview(
        "Ring 3",
        "Hal L",
        [
            "Ruhåret Gravhund",
            "Beagle"
        ]
    ),

    // Ring 4 - eksisterende mock-data
    10: mockRingOverview,

    // Ring 5
    11: createMockRingOverview(
        "Ring 5",
        "Hal J",
        [
            "Labrador Retriever"
        ]
    ),

    // Ring 6
    12: createMockRingOverview(
        "Ring 6",
        "Hal K",
        [
            "Tysk Wachtelhund",
            "Chihuahua, langhåret",
            "Chinese Crested"
        ]
    ),

    // Ring 7
    13: createMockRingOverview(
        "Ring 7",
        "Hal L",
        [
            "Löwchen",
            "Malteser",
            "Mops",
            "Pekingeser"
        ]
    ),

    // Ring 8
    14: createMockRingOverview(
        "Ring 8",
        "Hal M",
        [
            "Pudel, stor, grå/fawn",
            "Tibetansk Spaniel",
            "Tibetansk Terrier"
        ]
    )
};
