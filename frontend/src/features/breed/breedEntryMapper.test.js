import { describe, expect, it } from "vitest";
import { toDogRow } from "./breedEntryMapper.js";
import { toRingDogRow } from "../ring/ringMapper.js";

describe("toDogRow", () => {
    it("maps a judged breed dog to the same row as the ring page", () => {
        // Samme hund som henholdsvis EntryDogDTO (raceside) og RingDogDTO (ringside)
        const judging = {
            grade: "EXCELLENT", awards: ["CAC", "BIM"], classPlacement: 3, hasCk: true,
            sexPlacement: 1, critique: "Flot", judgedAt: "2026-11-07T09:08:00Z",
        };
        const breedDog = {
            id: 255, entryId: 189, catalogueNumber: 2, name: "Hund",
            judgings: [judging],
            dogShowingDTOList: [{
                ringId: 1, ringName: "Ring 1", ringStart: "10:00:00",
                plannedEntrance: "10:03:00", actualEntrance: "10:06:00", absent: false,
            }],
        };
        const ringDog = {
            dogId: 255, entryId: 189, catalogueNumber: 2, name: "Hund",
            plannedEntrance: "10:03:00", actualEntrance: "10:06:00", absent: false, ...judging,
        };

        expect(toDogRow(breedDog)).toEqual({ ...toRingDogRow(ringDog), ringId: 1, ringStart: "10:00:00" });
    });
});
