import {apiFetch} from "./ApiFetch.js"
const BASE_URL= "/api/dog"

export const getDogDetails = (id) => apiFetch(`${BASE_URL}/${id}`).json()