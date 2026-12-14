import GlobalNav from './GlobalNav.jsx';
import ContextualNav from './ContextualNav.jsx';

/**
 * Samler de to niveauer af navigation.
 * GlobalNav er altid synlig; ContextualNav skjuler sig selv,
 * hvis der ikke er et showday-id i context.
 */

export default function Navbar({ route, userName, onLogout, showDayId }) {
    return (
        <header>
            <GlobalNav
                route={route}
                userName={userName}
                onLogout={onLogout}
                showDayId={showDayId}
            />
            <ContextualNav route={route} />
        </header>
    );
}