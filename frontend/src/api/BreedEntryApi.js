import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api";

export const getEntriesFromBreed = (showDayId, breedId) =>
    apiFetch(`${BASE_URL}/showday/${showDayId}/breed/${breedId}`);
