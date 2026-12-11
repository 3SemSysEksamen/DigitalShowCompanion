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
export default function ErrorMessage({ title, error, onDismiss, children }) {
    if (!error) return null;

    const needsLogin = error.status === 401;

    return (
        // role="alert" får skærmlæsere til at læse fejlen op, når den dukker op
        <div className="error-message" role="alert">
            {title && <p className="error-message__title">{title}</p>}
            <p>{describeError(error)}</p>

            {(needsLogin || onDismiss || children) && (
                <div className="error-message__actions">
                    {needsLogin && <a className="btn" href="#/login">Log ind</a>}
                    {children}
                    {onDismiss && <Button variant="outline" onClick={onDismiss}>Luk</Button>}
                </div>
            )}
        </div>
    );
}
