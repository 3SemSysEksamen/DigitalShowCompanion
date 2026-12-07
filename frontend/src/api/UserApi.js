const BASE_URL = "/api/users";

export async function getFollowedDog(userId){
    const response = await fetch(`${BASE_URL}/${userId}/follows}`)

    if (!response.ok) {
        throw new Error(`Could not find followed dogs (status: ${response.status})`);
    }
    return respons.jason();
}

export async function followDog(userId, dogId){
    const response = await fetch(`${BASE_URL}/${userId}/follows/${dogId}`, metode: "POST"});

    if (!response.ok) {
        throw new Error(`Could not follow dog (status: ${response.status})`);
    }
}

export async function getFollowedDog(userId){
    const response = await fetch(`${BASE_URL}/${userId}/follows}`)

    if (!response.ok) {
        throw new Error(`Could not find followed dogs (status: ${response.status})`);
    }
    return respons.jason();
}



