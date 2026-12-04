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