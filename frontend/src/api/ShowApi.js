import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/show";

export const getShows = () => apiFetch(BASE_URL);
export const getShowPage = (id) => apiFetch(`${BASE_URL}/${id}`);
