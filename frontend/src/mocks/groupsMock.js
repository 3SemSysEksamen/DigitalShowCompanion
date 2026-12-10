export const groupsMock = [
    {
        groupNumber: 1,
        groupName: "Hyrde- og kvæghunde",
        breeds: [
            // ÆNDRET: `picture` omdøbt til `imageUrl` så det matcher
            // BreedCard + BreedViewDTO. bare for readability
            { id: 1, name: "Australian Cattle Dog", imageUrl: null, rings: ["Ring 1", "Ring 4"] },
            { id: 2, name: "Australian Shepherd", imageUrl: null, rings: ["Ring 4", "Ring 12"] },
            { id: 3, name: "Border Collie", imageUrl: null, rings: ["Ring 2"] },
            { id: 4, name: "Collie, korthåret", imageUrl: null, rings: ["Ring 1"] },
            { id: 5, name: "Collie, langhåret", imageUrl: null, rings: ["Ring 5"] }
        ]
    },
    {
        groupNumber: 2,
        groupName: "Pinscher, Schnauzer, Molosser og Sennenhunde",
        breeds: [
            { id: 6, name: "Dobermann", imageUrl: null, rings: ["Ring 3"] },
            { id: 7, name: "Rottweiler", imageUrl: null, rings: ["Ring 3"] }
        ]
    },
    {
        groupNumber: 3,
        groupName: "Terrier",
        breeds: [
            { id: 8, name: "Jack Russell Terrier", imageUrl: null, rings: ["Ring 6"] }
        ]
    }
];