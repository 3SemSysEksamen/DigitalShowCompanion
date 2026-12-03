import Button from './Button';

export default function Navbar() {
    return (
        <header className="navbar">
            <a href="/" className="navbar__brand">DKK Show Companion</a>

            <nav aria-label="Hovedmenu">
                <ul className="navbar__list">
                    <li><a href="#" className="navbar__link">Link</a></li> // skal populates
                </ul>
            </nav>

            <div className="navbar__actions">
                <Button variant="outline">Sign in</Button>
                <Button variant="primary">Register</Button>
            </div>
        </header>
    );
}