import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { ApiError, NETWORK_ERROR, apiFetch } from "./ApiFetch.js";

// apiFetch bruger browserens fetch og sessionStorage. I testene erstatter vi dem
// med simple stubs, så vi selv bestemmer, hvad "serveren" svarer.
beforeEach(() => {
    vi.stubGlobal("sessionStorage", { getItem: () => null });
});

afterEach(() => {
    vi.unstubAllGlobals();
});

describe("apiFetch", () => {
    it("læser status og detail fra backendens ProblemDetail", async () => {
        const problem = { status: 404, title: "Ikke fundet", detail: "Hunden med id 7 findes ikke." };
        vi.stubGlobal("fetch", vi.fn().mockResolvedValue(
            new Response(JSON.stringify(problem), { status: 404 })));

        const error = await apiFetch("/api/x").catch(e => e);

        expect(error).toBeInstanceOf(ApiError);
        expect(error.status).toBe(404);
        expect(error.detail).toBe("Hunden med id 7 findes ikke.");
    });

    it("giver NETWORK_ERROR, når serveren slet ikke svarer", async () => {
        vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));

        const error = await apiFetch("/api/x").catch(e => e);

        expect(error.status).toBe(NETWORK_ERROR);
        expect(error.detail).toBeNull();
    });
});
