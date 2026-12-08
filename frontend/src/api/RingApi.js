import { apiFetch } from "./ApiFetch.js";

const CATALOGUE_URL = "/api/catalogue";
const RING_URL = "/api/ring";

export const getRingList = (showDayId) =>
    apiFetch(`${CATALOGUE_URL}/show-day/${showDayId}/ring-list`);

// RingController: @RequestMapping("/api/ring") + @GetMapping("/rings/{ringId}")
export const getRingDetails = (ringId) =>
    apiFetch(`${RING_URL}/rings/${ringId}`);
export const getGroups = (showDayId) =>
    apiFetch(`${BASE_URL}/groups?showDayId=${showDayId}`);
