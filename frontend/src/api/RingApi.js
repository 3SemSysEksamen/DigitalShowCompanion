import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/catalogue";

export const getRingView = (showDayId) =>
    apiFetch(`${BASE_URL}/show-day/${showDayId}/ring-view`);
