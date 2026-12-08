import Button from './Button';

export default function Navbar() {
    return (
        <header className="navbar">
            <a href="#/" className="navbar__brand">DKK Show Companion</a>

            <nav aria-label="Hovedmenu">
                <ul className="navbar__list">
                    <li><a href="#/shows" className="navbar__link">Udstillinger</a></li>
                    {/* DEV: midlertidige genveje til én bestemt dag (showDay 7).
                    Skal fjernes inden aflevering, man kommer dertil via udstillingssiden. */}
                    <li><a href="#/showday/7/groups" className="navbar__link">Grupper</a></li>
                    <li><a href="#/showday/7/rings" className="navbar__link">Ringe</a></li>
                    <li><a href="#/showday/7/breed/420" className="navbar__link">Racer</a></li>

                    <li><a href="#/styleguide" className="navbar__link">Style Guide</a></li>
                    <li><a href="#/groups" className="navbar__link">Grupper</a></li>
                    <li><a href="#/ring-list" className="navbar__link">Ringe</a></li>
                    <li><a href="#/follows" className="navbar__link">Fulgte hunde</a></li>
                    {import.meta.env.DEV && (
                        <li><a href="#/styleguide" className="navbar__link">Style Guide</a></li>
                    )}
                </ul>
            </nav>

            <div className="navbar__actions">
                <Button variant="outline">Sign in</Button>
                <Button variant="primary">Register</Button>
            </div>
        </header>
    );
}