import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/dog";

export const dog = (id) => apiFetch(`${BASE_URL}/${id}`);