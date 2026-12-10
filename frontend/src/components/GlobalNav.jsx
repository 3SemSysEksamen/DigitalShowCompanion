/**
 * Den overordnede, globale navigation (Tier 1).
 * Ligger altid i toppen af appen.
 *
 * Bemærk: Nogle links er pt. døde placeholders (href="#"),
 * indtil siderne er bygget færdige.
 *
 * Bruger route fra App.jsx for at håndtere active state.
 */
export default function GlobalNav({ route }) {
    // "Udstillinger" skal være aktiv på alle show-relaterede sider.
    const isShowsActive = route === '#/shows' || route.startsWith('#/showday/');

    // Vi bruger en lille hjælpefunktion til at tilføje klassen betinget.
    const linkClass = (isActive) =>
        `navbar__link ${isActive ? 'navbar__link--active' : ''}`.trim();

    return (
        <nav className="navbar">
            <a href="#/shows" className="navbar__brand">
                DKK Show Companion
            </a>

            <ul className="navbar__list">
                <li>
                    <a href="#/shows" className={linkClass(isShowsActive)}>
                        Udstillinger
                    </a>
                </li>
                {/* De næste sider er ikke bygget endnu, så de er aldrig 'active' */}
                <li><a href="#/activities" className={linkClass(false)}>Aktiviteter</a></li>
                <li><a href="#/entries" className={linkClass(false)}>Tilmeldinger</a></li>
                <li><a href="#/join" className={linkClass(false)}>Bliv medlem</a></li>
                <li><a href="#/profile" className={linkClass(false)}>Min Side</a></li>
            </ul>

            <div className="navbar__actions">
                <button type="button" className="btn btn--outline" onClick={() => console.log('Login clicked')}>
                    Sign in
                </button>
                <button type="button" className="btn" onClick={() => console.log('Register clicked')}>
                    Register
                </button>
            </div>
        </nav>
    );
}