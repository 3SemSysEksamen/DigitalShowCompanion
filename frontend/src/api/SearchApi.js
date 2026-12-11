import {apiFetch} from "./ApiFetch.js";

export const search = (showDayId, query) => {
    const params = new URLSearchParams({ q: query });
    if (showDayId) params.append("showDayId", showDayId);
    return apiFetch(`/api/search?${params}`);
};