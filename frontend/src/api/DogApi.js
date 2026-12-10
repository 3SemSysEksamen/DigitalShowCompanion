import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/dog";
const showDay_URL = "/api/showday"

export const dog = (showDayId, id) => apiFetch(`${showDay_URL}/${showDayId}${BASE_URL}/${id}`);