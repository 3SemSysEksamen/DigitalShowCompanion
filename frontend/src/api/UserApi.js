
import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/users";

export async function getFollowedDog(userId) {
    return apiFetch(`${BASE_URL}/${userId}/dog-follows`);
}

export async function followDog(userId, dogId) {
    return apiFetch(`${BASE_URL}/${userId}/dog-follows/${dogId}`, { method: "POST" });
}

export async function unfollowDog(userId, dogId) {
    return apiFetch(`${BASE_URL}/${userId}/dog-follows/${dogId}`, { method: "DELETE" });
}

export async function getFollowedRings(userId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follows`);
}

export async function followRing(userId, ringId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follows/${ringId}`, { method: "POST" });
}

export async function unfollowRing(userId, ringId) {
    return apiFetch(`${BASE_URL}/${userId}/ring-follows/${ringId}`, { method: "DELETE" });
}
