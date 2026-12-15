import { PLACEMENT_KIND, placementLabel } from './placementLabel.js';

// DKK's kortfarver: 1. vinder rød, 2. blå, 3. gul, 4. grøn.
// Over 4. plads placeres hunden, men får intet kort -> neutral.
// BIK-placeringer (kind = SEX) bruger samme kortfarver, men inverteret (#171),
// så de ikke forveksles med placeringen i egen klasse.
export default function PlacementBadge({ place, kind = PLACEMENT_KIND.CLASS, label }) {
    if (!place) return null;
    const tone = place <= 4 ? place : 'none';
    const inverted = kind === PLACEMENT_KIND.SEX ? ' placement--inverted' : '';

    return (
        <span className={`placement placement--${tone}${inverted}`}>
            {label ?? placementLabel(place, kind)}
        </span>
    );
}
