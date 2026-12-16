import { useEffect, useRef, useState } from 'react';

/**
 * Hamburgermenu til mobilvisning (#171).
 *
 * Renderer en knap + en container med menupunkterne (children).
 * På desktop er knappen skjult, og containeren bruger `display: contents`,
 * så punkterne ligger direkte i navbarens flex-layout som før.
 * På smalle skærme er containeren skjult, indtil knappen åbner den.
 *
 * Menuen lukker, når man vælger et punkt (klik på link/knap eller hashchange),
 * og når man trykker Escape (fokus sendes så tilbage til knappen).
 */
export default function HamburgerMenu({ id, children }) {
    const [open, setOpen] = useState(false);
    const buttonRef = useRef(null);

    // Luk ved navigation, også hvis den ikke kommer fra et klik i menuen
    useEffect(() => {
        const close = () => setOpen(false);
        window.addEventListener('hashchange', close);
        return () => window.removeEventListener('hashchange', close);
    }, []);

    // Escape lytter kun, mens menuen er åben, så vi ikke stjæler fokus ellers
    useEffect(() => {
        if (!open) return undefined;
        function handleKeyDown(event) {
            if (event.key === 'Escape') {
                setOpen(false);
                buttonRef.current?.focus();
            }
        }
        document.addEventListener('keydown', handleKeyDown);
        return () => document.removeEventListener('keydown', handleKeyDown);
    }, [open]);

    // Klik på et link eller en knap i menuen = brugeren har valgt et punkt
    function handleMenuClick(event) {
        if (event.target.closest('a, button')) setOpen(false);
    }

    return (
        <>
            <button
                ref={buttonRef}
                type="button"
                className="navbar__toggle"
                aria-expanded={open}
                aria-controls={id}
                aria-label={open ? 'Luk menu' : 'Åbn menu'}
                onClick={() => setOpen(prev => !prev)}
            >
                <span className="navbar__toggle-bar" aria-hidden="true" />
                <span className="navbar__toggle-bar" aria-hidden="true" />
                <span className="navbar__toggle-bar" aria-hidden="true" />
            </button>

            <div
                id={id}
                className={`navbar__menu${open ? ' navbar__menu--open' : ''}`}
                onClick={handleMenuClick}
            >
                {children}
            </div>
        </>
    );
}
