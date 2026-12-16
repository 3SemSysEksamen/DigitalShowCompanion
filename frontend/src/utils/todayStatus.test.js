import { describe, expect, it } from "vitest";
import { queueText } from "./todayStatus.js";

describe("queueText", () => {
    it("shows dogs ahead, wait and expected clock time", () => {
        expect(queueText({ dogsAhead: 12, waitMinutes: 35, estimatedStart: "10:35:00" }))
            .toBe("12 hunde foran · ca. 35 min (kl. 10:35)");
        expect(queueText({ dogsAhead: 1, waitMinutes: 75, estimatedStart: null }))
            .toBe("1 hund foran · ca. 1 t 15 min");
    });

    it("handles own turn and missing estimate", () => {
        expect(queueText({ dogsAhead: 0, waitMinutes: 0 })).toBe("Din hund bedømmes nu");
        expect(queueText({ dogsAhead: null })).toBe("Intet tidsestimat for ringen endnu");
    });
});
