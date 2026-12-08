import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/show";

export const getEntriesFromBreed = (showDayId, breedId) =>
    apiFetch(`${BASE_URL}/showday/${showDayId}/breed/${breedId}`);
