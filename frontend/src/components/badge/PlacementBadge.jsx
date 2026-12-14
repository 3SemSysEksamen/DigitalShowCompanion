// DKK's kortfarver: 1. vinder rød, 2. blå, 3. gul, 4. grøn.
// Over 4. plads placeres hunden, men får intet kort -> neutral.
export default function PlacementBadge({ place, label }) {
    if (!place) return null;
    const tone = place <= 4 ? place : 'none';

    return (
        <span className={`placement placement--${tone}`}>
            {label ?? `${place}. plads`}
        </span>
    );
}