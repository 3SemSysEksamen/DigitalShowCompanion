// ÆNDRET: hele filen bruger nu apiFetch fra ApiFetch.js, ligesom
// BreedEntryApi, DogApi og RingApi. Det giver Authorization-header,
// 204-håndtering og ApiError med status oveni.
// ÅBENT SPØRGSMÅL: Er det bevidst at follow/unfollow ikke bruger
// ApiError i dag? Hvis nogen fanger `err.status` fra disse kald,
// skal de rettes til at læse `err.status` (samme som ApiError-status).
import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/user";

export async function getFollowedDog(userId) {
    // apiFetch returnerer allerede JSON (eller null ved 204).
    return apiFetch(`${BASE_URL}/${userId}/dog-follow`);
}

export async function followDog(userId, dogId) {
    // POST giver 204 No Content — apiFetch returnerer null.
    // Vi kaster ikke hvis det lykkes; fejl kaster ApiError automatisk.
    return apiFetch(`${BASE_URL}/${userId}/dog-follow/${dogId}`, { method: "POST" });
}

export async function unfollowDog(userId, dogId) {
    return apiFetch(`${BASE_URL}/${userId}/dog-follow/${dogId}`, { method: "DELETE" });
}

export async function getFollowedRings(userId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follow`);
}

export async function followRing(userId, ringId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follow/${ringId}`, { method: "POST" });
}

export async function unfollowRing(userId, ringId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follow/${ringId}`, { method: "DELETE" });
}



