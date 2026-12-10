import { describe, expect, it } from "vitest";
import { ApiError, NETWORK_ERROR } from "../api/ApiFetch.js";
import { describeError } from "./errorMessage.js";

describe("describeError", () => {
    it("uses the backend message on 404 but never on 500", () => {
        expect(describeError(new ApiError(404, "x", "Hunden med id 7 findes ikke.")))
            .toBe("Hunden med id 7 findes ikke.");
        expect(describeError(new ApiError(500, "x", "NullPointerException i RingMapper")))
            .not.toContain("NullPointerException");
    });

    it("uses its own texts for network errors, 401 and non-API errors", () => {
        expect(describeError(new ApiError(NETWORK_ERROR, "x"))).toContain("forbindelse");
        expect(describeError(new ApiError(401, "x"))).toContain("logget ind");
        expect(describeError(new TypeError("undefined is not a function"))).toBe("Der skete en uventet fejl.");
    });
});
