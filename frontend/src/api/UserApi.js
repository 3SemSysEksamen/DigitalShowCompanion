const BASE_URL = "/api/users";

export async function getFollowedDog(userId){
    const response = await fetch(`${BASE_URL}/${userId}/follows`);

    if (!response.ok) {
        throw new Error(`Could not find followed dogs (status: ${response.status})`);
    }
    return response.json();
}

export async function followDog(userId, dogId){
    const response = await fetch(`${BASE_URL}/${userId}/follows/${dogId}`, { method: `POST`});

    if (!response.ok) {
        throw new Error(`Could not follow dog (status: ${response.status})`);
    }
}

export async function unfollowDog(userId, dogId){
    const response = await fetch(`${BASE_URL}/${userId}/follows/${dogId}`, { method: `DELETE`});

    if (!response.ok) {
    throw new Error(`Could not unfollow dog (status: ${response.status})`);
    }
}

export async function getFollowedRings(userId) {
    const response = await fetch(`${BASE_URL}/${userId}/ring-follows`);

    if (!response.ok) {
        throw new Error(`Could not find followed rings (status: ${response.status})`);
    }

    return response.json();
}

export async function followRing(userId, ringId) {
    const response = await fetch(
        `${BASE_URL}/${userId}/ring-follows/${ringId}`,
        { method: "POST" }
    );

    if (!response.ok) {
        throw new Error(`Could not follow ring (status: ${response.status})`);
    }
}

export async function unfollowRing(userId, ringId) {
    const response = await fetch(
        `${BASE_URL}/${userId}/ring-follows/${ringId}`,
        { method: "DELETE" }
    );

    if (!response.ok) {
        throw new Error(`Could not unfollow ring (status: ${response.status})`);
    }
}



