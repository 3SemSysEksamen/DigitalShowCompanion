import { useShowDayId } from '../../context/ShowDayContext.jsx';
import { useShowName } from '../../hooks/useShowName.js';

/**
 * Kontekstuel navigation (Tier 2) der kun vises, når brugeren
 * befinder sig inde på en specifik udstillingsdag (#/showday/:id/...).
 *
 * ShowName hentes fra vores hook, som tager vores showDayId herfra.
 *
 * Tager `route` ind for at vide hvilken underside af showet brugeren er på.
 */
export default function ContextualNav({ route }) {
    const showDayId = useShowDayId();
    const showName = useShowName(showDayId);

    if (!showDayId) return null;

    const basePath = `#/showday/${showDayId}`;

    // Her matcher vi specifikke sider.
    // Bemærk: Både /groups og /rings hører under "Katalog" i din wireframe.
    const isGroupsActive = route.includes('/groups') || route.includes('/breed');
    const isRingsActive = route.includes('/rings') || route.includes('/ring/');
    const isFollowsActive = route.includes('/follows');
    const isInfoActive = route.includes('/info');
    const isContactActive = route.includes('/contact');
    const isHelpActive = route.includes('/help');

    const linkClass = (isActive) =>
        `navbar__link ${isActive ? 'navbar__link--active' : ''}`.trim();

    return (
        <nav className="navbar navbar--contextual">
            <span className="navbar__brand">
                {showName ?? `Udstilling #${showDayId}`}
            </span>

            <ul className="navbar__list">
                <li>
                    <a href={`${basePath}/groups`} className={linkClass(isGroupsActive)}>
                        Katalog - grupper
                    </a>
                </li>
                <li>
                    <a href={`${basePath}/rings`} className={linkClass(isRingsActive)}>
                        Katalog - ringe
                    </a>
                </li>
                <li>
                    <a href={`${basePath}/follows`} className={linkClass(isFollowsActive)}>
                        Følger
                    </a>
                </li>
                <li>
                    <a href={`${basePath}/info`} className={linkClass(isInfoActive)}>
                        Praktisk info
                    </a>
                </li>
                <li>
                    <a href={`${basePath}/contact`} className={linkClass(isContactActive)}>
                        Kontakt
                    </a>
                </li>
                <li>
                    <a href={`${basePath}/help`} className={linkClass(isHelpActive)}>
                        Hjælp
                    </a>
                </li>
            </ul>
        </nav>
    );
}