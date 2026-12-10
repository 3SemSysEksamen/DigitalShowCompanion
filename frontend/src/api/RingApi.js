import { apiFetch } from "./ApiFetch.js";

const RING_URL = "/api/showday";

export const getRingList = (showDayId) =>
    apiFetch(`${RING_URL}/${showDayId}/ring`);

// RingRestController: @RequestMapping("/api/showday/{showDayId}/ring") + @GetMapping("/{ringId}")
export const getRingDetails = (showDayId, ringId) =>
    apiFetch(`${RING_URL}/${showDayId}/ring/${ringId}`);
export const getGroups = (showDayId) =>
    apiFetch(`${RING_URL}/${showDayId}/group`);
