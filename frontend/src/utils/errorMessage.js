import { ApiError, NETWORK_ERROR } from "../api/ApiFetch.js";

/**
 * Oversætter en fejl til en tekst, der kan vises for brugeren.
 *
 * Ét sted for alle fejltekster, så siderne ikke hver især skal kende til statuskoder.
 * Backendens egen besked (`detail`) bruges kun ved 404, hvor den er skrevet til
 * brugeren ("Hunden med id 7 findes ikke."). Ved andre fejl kan den være teknisk.
 */
export function describeError(error) {
    if (!(error instanceof ApiError)) {
        return "Der skete en uventet fejl.";
    }

    switch (true) {
        case error.status === NETWORK_ERROR:
            return "Vi kan ikke få forbindelse til serveren. Tjek din internetforbindelse og prøv igen.";
        case error.status === 401:
            return "Du skal være logget ind for at se dette.";
        case error.status === 403:
            return "Du har ikke adgang til dette.";
        case error.status === 404:
            return error.detail ?? "Det, du leder efter, findes ikke.";
        case error.status < 500:
            return "Forespørgslen kunne ikke behandles.";
        default:
            return "Der skete en fejl på serveren. Prøv igen om lidt.";
    }
}
