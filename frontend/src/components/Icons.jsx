/**
 * Ikoner som inline-SVG-komponenter.
 *
 * Alle ikoner:
 *   - bruger fill="currentColor" så de arver tekstfarven
 *   - har viewBox (skaleres frit af CSS)
 *   - er aria-hidden by default — de er dekorative, teksten bærer meningen
 *     (sæt aria-label på forældre-elementet, hvis et ikon står alene)
 */
const base = { 'aria-hidden': 'true', viewBox: '0 0 24 24', focusable: 'false' };

export function PhoneIcon(props) {
    return (
        <svg {...base} {...props}>
            <path fill="currentColor" d="..." />
        </svg>
    );
}

export function LinkIcon(props) {
    return (
        <svg {...base} {...props}>
            <path fill="currentColor" d="..." />
        </svg>
    );
}