// Status for fejl, hvor vi slet ikke fik svar fra serveren (netværk nede, backend stoppet).
// 0 er ikke en rigtig HTTP-status, så den kan ikke forveksles med et svar fra serveren.
export const NETWORK_ERROR = 0;

export class ApiError extends Error {
    /**
     * @param {number} status  HTTP-status, eller NETWORK_ERROR
     * @param {string} message teknisk besked til console/log
     * @param {string|null} detail brugervenlig besked fra backendens ProblemDetail, hvis der er en
     * @param {string|null} code fast fejlkode fra backenden, fx "CATALOGUE_NOT_PUBLISHED", hvis der er en
     */
    constructor(status, message, detail = null, code = null) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.detail = detail;
        this.code = code;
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
        throw await toApiError(response);
    }

    return response.status === 204 ? null : response.json();
}

// Backenden svarer på fejl med ProblemDetail (RFC 9457):
// { "status": 404, "title": "Ikke fundet", "detail": "Hunden med id 7 findes ikke." }
// Nogle fejl har også en fast "code", som en side kan reagere på (se GroupsPage).
// Ikke alle fejl kommer fra vores backend (fx nginx eller Vite-proxyen), så body kan mangle.
async function toApiError(response) {
    const body = await response.json().catch(() => null);
    const detail = body?.detail ?? null;
    const code = body?.code ?? null;
    return new ApiError(response.status, detail ?? `${response.status} ${response.statusText}`, detail, code);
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
        throw new ApiError(NETWORK_ERROR, "Kan ikke få forbindelse til serveren");
    }
}
