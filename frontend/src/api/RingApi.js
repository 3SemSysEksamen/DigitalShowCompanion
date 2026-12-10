import { apiFetch } from "./ApiFetch.js";

const CATALOGUE_URL = "/api/catalogue";
const RING_URL = "/api/showday";

export const getRingList = (showDayId) =>
    apiFetch(`${RING_URL}/${showDayId}/ring`);

// RingController: @RequestMapping("/api/ring") + @GetMapping("/rings/{ringId}")
export const getRingDetails = (ringId) =>
    apiFetch(`${RING_URL}/${showDayId}/ring/${ringId}`);
export const getGroups = (showDayId) =>
    apiFetch(`${RING_URL}/${showDayId}/group`);
