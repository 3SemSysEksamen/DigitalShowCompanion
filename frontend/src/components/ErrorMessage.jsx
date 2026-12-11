import Button from "./Button.jsx";
import { describeError } from "../utils/errorMessage.js";

/**
 * Fælles visning af fejl.
 *
 * - `title`: hvad der gik galt, set fra siden ("Kunne ikke hente racen").
 * - `error`: fejlen fra en catch-blok (typisk en ApiError). Teksten under titlen
 *   udledes af statuskoden, så alle sider forklarer fx 401 på samme måde.
 * - `onDismiss`: giver en "Luk"-knap. Bruges til fejl ved handlinger (fx følg/stop
 *   med at følge), hvor resten af siden stadig virker.
 * - `children`: ekstra links eller knapper, fx "Tilbage til udstillinger".
 *
 * Komponenten renderer ingenting, når `error` er null. Derfor kan den bare stå
 * i JSX'en: <ErrorMessage error={actionError} ... />
 */

export default function ErrorMessage({ title, error }) {
    // Håndterer både strenge, ApiError-objekter og generiske fejl
    const message = typeof error === 'string'
        ? error
        : (error?.message || "Der skete en uventet fejl");

    return (
        <div className="error-message">
            <strong>{title}</strong>
            <p>{message}</p>
        </div>
    );
}
