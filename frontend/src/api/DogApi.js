import { apiFetch } from "./ApiFetch.js"
const BASE_URL= "/api/dog"

export const dogFetch = (id) => apiFetch(`${BASE_URL}/${id}`).resolve