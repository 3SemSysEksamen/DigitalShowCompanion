
export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

export async function apiFetch(path, options = {}) {
    const response = await send(path, options);

    if (response.status === 401 && sessionStorage.getItem("jwtToken")) {
        // Tokenet er udløbet/ugyldigt: smid det væk og giv App besked,
        // så navbaren ikke bliver ved med at vise brugeren som logget ind.
        sessionStorage.removeItem("jwtToken");
        window.dispatchEvent(new Event("auth:expired"));
    }

    if (!response.ok) {
        const body = await response.json().catch(() => null);
        throw new ApiError(response.status, body?.message ?? response.statusText);
    }

    return response.status === 204 ? null : response.json();
}

async function send(path, options) {
    const token = sessionStorage.getItem("jwtToken");

    const headers = {...options.headers};

    if (options.body) {
        headers["Content-Type"] = "application/json";
    }

    if (token) {
        headers.Authorization = token;
    }

    try {
        return await fetch(path, {...options, method: options.method ?? "GET", headers});
    } catch {
        throw new ApiError(503, "Can't reach server");
    }
}
