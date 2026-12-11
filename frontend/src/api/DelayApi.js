import { apiFetch } from './ApiFetch.js';

export const getRingDelay      = (ringId) => apiFetch(`/api/delays/${ringId}/ring`);
export const getEntryEstimates = (ringId) => apiFetch(`/api/delays/${ringId}/entries`);