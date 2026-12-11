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
    it("reads status and detail from the backend ProblemDetail", async () => {
        const problem = { status: 404, title: "Ikke fundet", detail: "Hunden med id 7 findes ikke." };
        vi.stubGlobal("fetch", vi.fn().mockResolvedValue(
            new Response(JSON.stringify(problem), { status: 404 })));

        const error = await apiFetch("/api/x").catch(e => e);

        expect(error).toBeInstanceOf(ApiError);
        expect(error.status).toBe(404);
        expect(error.detail).toBe("Hunden med id 7 findes ikke.");
        expect(error.code).toBeNull();
    });

    it("reads the error code when the backend sends one", async () => {
        const problem = { status: 404, detail: "Kataloget ... er ikke offentliggjort endnu.", code: "CATALOGUE_NOT_PUBLISHED" };
        vi.stubGlobal("fetch", vi.fn().mockResolvedValue(
            new Response(JSON.stringify(problem), { status: 404 })));

        const error = await apiFetch("/api/x").catch(e => e);

        expect(error.code).toBe("CATALOGUE_NOT_PUBLISHED");
    });

    it("returns NETWORK_ERROR when the server does not respond", async () => {
        vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));

        const error = await apiFetch("/api/x").catch(e => e);

        expect(error.status).toBe(NETWORK_ERROR);
        expect(error.detail).toBeNull();
    });
});
