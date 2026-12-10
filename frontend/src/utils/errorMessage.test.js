import { describe, expect, it } from "vitest";
import { ApiError, NETWORK_ERROR } from "../api/ApiFetch.js";
import { describeError } from "./errorMessage.js";

describe("describeError", () => {
    it("bruger backendens besked ved 404, men aldrig ved 500", () => {
        expect(describeError(new ApiError(404, "x", "Hunden med id 7 findes ikke.")))
            .toBe("Hunden med id 7 findes ikke.");
        expect(describeError(new ApiError(500, "x", "NullPointerException i RingMapper")))
            .not.toContain("NullPointerException");
    });

    it("giver egne tekster for netværksfejl, 401 og fejl, der ikke kommer fra API'et", () => {
        expect(describeError(new ApiError(NETWORK_ERROR, "x"))).toContain("forbindelse");
        expect(describeError(new ApiError(401, "x"))).toContain("logget ind");
        expect(describeError(new TypeError("undefined is not a function"))).toBe("Der skete en uventet fejl.");
    });
});
