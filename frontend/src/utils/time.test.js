import { describe, expect, it } from "vitest";
import { formatJudgedTime, judgedDate } from "./time.js";

describe("formatJudgedTime", () => {
    it("shows a UTC instant in Danish time, winter and summer", () => {
        // 5/12 er vintertid (UTC+1), 15/6 er sommertid (UTC+2)
        expect(formatJudgedTime("2026-12-05T09:17:00Z")).toBe("10:17");
        expect(formatJudgedTime("2026-06-15T08:30:00Z")).toBe("10:30");
    });

    it("returns null for missing or invalid input", () => {
        expect(formatJudgedTime(null)).toBeNull();
        expect(formatJudgedTime("ikke en dato")).toBeNull();
    });
});

describe("judgedDate", () => {
    it("uses the Danish calendar date, not the UTC date", () => {
        // 23:30 UTC den 4/12 er 00:30 dansk tid den 5/12
        expect(judgedDate("2026-12-04T23:30:00Z")).toBe("2026-12-05");
    });
});
