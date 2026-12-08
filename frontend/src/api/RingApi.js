import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/catalogue";

export const getRingList = (showDayId) =>
    apiFetch(`${BASE_URL}/show-day/${showDayId}/ring-list`);

export const getGroups = (showDayId) =>
    apiFetch(`${BASE_URL}/groups?showDayId=${showDayId}`);
