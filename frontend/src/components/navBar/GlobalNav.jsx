/**
 * Den overordnede, globale navigation (Tier 1).
 * Ligger altid i toppen af appen.
 *
 * Bemærk: Nogle links er pt. døde placeholders (href="#"),
 * indtil siderne er bygget færdige.
 *
 * Bruger route fra App.jsx for at håndtere active state.
 */

import SearchBar from './SearchBar.jsx';
import HamburgerMenu from './HamburgerMenu.jsx';
import {DkkLogoIcon} from "../Icons.jsx";

export default function GlobalNav({ route, userName, onLogout, showDayId }) {
    // "Udstillinger" skal være aktiv på alle show-relaterede sider.
    const isShowsActive = route === '#/shows' || route.startsWith('#/showday/');

    const linkClass = (isActive) =>
        `navbar__link ${isActive ? 'navbar__link--active' : ''}`.trim();

    return (
        <nav className="navbar">
            {/*<DkkLogoIcon aria-hidden="true" size="auto"/>*/}
            <a href="/" className="navbar__brand">
                DKK <span className="navbar__brand-sub">Digital Show Companion</span>
            </a>

            {/* Søgefelt: ligger uden for hamburgermenuen, så det altid er synligt */}
            <div className="navbar__search">
                <SearchBar showDayId={showDayId} />
            </div>

            {/* Menupunkter + login: bag hamburger-knap på mobil, uændret på desktop */}
            <HamburgerMenu id="global-nav-menu">
                <ul className="navbar__list">
                    <li>
                        <a href="#/shows" className={linkClass(isShowsActive)}>
                            Udstillinger
                        </a>
                    </li>
                    <li><a href="#/activities" className={linkClass(false)}>Aktiviteter</a></li>
                    <li><a href="#/entries" className={linkClass(false)}>Tilmeldinger</a></li>
                    <li><a href="#/join" className={linkClass(false)}>Bliv medlem</a></li>
                    <li><a href="#/profile" className={linkClass(false)}>Min Side</a></li>
                </ul>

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
                            <a href="#/login" className="btn btn--outline">Log ind</a>
                            <a href="#/register" className="btn">Registrer</a>
                        </>
                    )}
                </div>
            </HamburgerMenu>
        </nav>
    );
}