// ÆNDRET: hele filen bruger nu apiFetch fra ApiFetch.js, ligesom
// BreedEntryApi, DogApi og RingApi. Det giver Authorization-header,
// 204-håndtering og ApiError med status oveni.
// ÅBENT SPØRGSMÅL: Er det bevidst at follow/unfollow ikke bruger
// ApiError i dag? Hvis nogen fanger `err.status` fra disse kald,
// skal de rettes til at læse `err.status` (samme som ApiError-status).
import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/users";

export async function getFollowedDog(userId) {
    // apiFetch returnerer allerede JSON (eller null ved 204).
    return apiFetch(`${BASE_URL}/${userId}/follows`);
}

export async function followDog(userId, dogId) {
    // POST giver 204 No Content — apiFetch returnerer null.
    // Vi kaster ikke hvis det lykkes; fejl kaster ApiError automatisk.
    return apiFetch(`${BASE_URL}/${userId}/follows/${dogId}`, { method: "POST" });
}

export async function unfollowDog(userId, dogId) {
    return apiFetch(`${BASE_URL}/${userId}/follows/${dogId}`, { method: "DELETE" });
}