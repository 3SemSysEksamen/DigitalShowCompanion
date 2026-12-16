/**
 * Den overordnede, globale navigation (Tier 1).
 * Ligger altid i toppen af appen.
 *
 * Bemærk: Nogle links er pt. døde placeholders (href="#"),
 * indtil siderne er bygget færdige.
 *
 * Bruger route fra App.jsx for at håndtere active state.
 */

import { Link } from 'react-router';
import SearchBar from './SearchBar.jsx';
import {DkkLogoIcon} from "../Icons.jsx";

export default function GlobalNav({ route, userName, onLogout, showDayId }) {
    // "Udstillinger" skal være aktiv på alle show-relaterede sider.
    const isShowsActive = route === '/' || route === '/shows' || route.startsWith('/showday/');

    const linkClass = (isActive) =>
        `navbar__link ${isActive ? 'navbar__link--active' : ''}`.trim();

    return (
        <nav className="navbar">
            {/*<DkkLogoIcon aria-hidden="true" size="auto"/>*/}
            <Link to="/" className="navbar__brand">
                DKK <span className="navbar__brand-sub">Digital Show Companion</span>
            </Link>

            <ul className="navbar__list">
                <li>
                    <Link to="/shows" className={linkClass(isShowsActive)}>
                        Udstillinger
                    </Link>
                </li>
                <li><Link to="/activities" className={linkClass(false)}>Aktiviteter</Link></li>
                <li><Link to="/entries" className={linkClass(false)}>Tilmeldinger</Link></li>
                <li><Link to="/join" className={linkClass(false)}>Bliv medlem</Link></li>
                <li><Link to="/profile" className={linkClass(false)}>Min Side</Link></li>
            </ul>

            {/* Søgefelt */}
            <div className="navbar__search">
                <SearchBar showDayId={showDayId} />
            </div>

            {/* Johans login flow integreret */}
            <div className="navbar__actions">
                {userName ? (
                    <>
                        <span className="navbar__username">{userName}</span>
                        <button type="button" className="btn" onClick={onLogout}>
                            Log ud
                        </button>
                    </>
                ) : (
                    <>
                        <Link to="/login" className="btn btn--outline">Log ind</Link>
                        <Link to="/register" className="btn">Registrer</Link>
                    </>
                )}
            </div>
        </nav>
    );
}