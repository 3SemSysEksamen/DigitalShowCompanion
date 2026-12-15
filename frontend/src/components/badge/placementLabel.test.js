import { describe, expect, it } from "vitest";
import { PLACEMENT_KIND, placementLabel } from "./placementLabel.js";

describe("placementLabel", () => {
    it("distinguishes class placement from BIK placement", () => {
        expect(placementLabel(1)).toBe("1. i klassen");
        expect(placementLabel(1, PLACEMENT_KIND.CLASS)).toBe("1. i klassen");
        expect(placementLabel(2, PLACEMENT_KIND.SEX)).toBe("BIK 2");
    });

    it("returns an empty string when there is no placement", () => {
        expect(placementLabel(null)).toBe("");
        expect(placementLabel(0, PLACEMENT_KIND.SEX)).toBe("");
    });
});
