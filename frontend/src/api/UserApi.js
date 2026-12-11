// Den indloggede brugers fulgte hunde og ringe.
// "me" betyder: backenden finder brugeren ud fra login-tokenet (JWT'en), som apiFetch
// sender med. Derfor skal frontenden ikke kende eller sende et bruger-id.
// Er man ikke logget ind, svarer backenden 401, og apiFetch kaster en ApiError.
import { apiFetch } from "./ApiFetch.js";

const BASE_URL = "/api/user/me";

export async function getFollowedDog() {
    return apiFetch(`${BASE_URL}/dog-follow`);
}

export async function followDog(dogId) {
    // POST giver 204 No Content, så apiFetch returnerer null
    return apiFetch(`${BASE_URL}/dog-follow/${dogId}`, { method: "POST" });
}

export async function unfollowDog(dogId) {
    return apiFetch(`${BASE_URL}/dog-follow/${dogId}`, { method: "DELETE" });
}

export async function getFollowedRings() {
    return apiFetch(`${BASE_URL}/ring-follow`);
}

export async function followRing(ringId) {
    return apiFetch(`${BASE_URL}/ring-follow/${ringId}`, { method: "POST" });
}

export async function unfollowRing(ringId) {
    return apiFetch(`${BASE_URL}/ring-follow/${ringId}`, { method: "DELETE" });
}
