import { describe, expect, it } from "vitest";
import { parseNumericParams, showDayIdFromPath } from "./routeParams.js";

describe("parseNumericParams", () => {
    it("converts numeric route params to numbers", () => {
        expect(parseNumericParams({ showDayId: "7", ringId: "26" })).toEqual({ showDayId: 7, ringId: 26 });
    });

    it("returns null when a param is not a number", () => {
        expect(parseNumericParams({ showDayId: "7", dogId: "abc" })).toBeNull();
        expect(parseNumericParams({ showId: "" })).toBeNull();
    });
});

describe("showDayIdFromPath", () => {
    it("reads the show day id from showday paths only", () => {
        expect(showDayIdFromPath("/showday/7/rings")).toBe(7);
        expect(showDayIdFromPath("/showday/7")).toBe(7);
        expect(showDayIdFromPath("/shows")).toBeNull();
        expect(showDayIdFromPath("/dog/5")).toBeNull();
    });
});
