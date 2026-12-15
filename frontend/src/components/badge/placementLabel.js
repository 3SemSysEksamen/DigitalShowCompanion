// Hvilket niveau en placering hører til (#171):
// CLASS = placering i egen klasse, SEX = BIK (bedste han/tæve mod de andre klassevindere).
export const PLACEMENT_KIND = {
    CLASS: 'class',
    SEX: 'sex',
};

/**
 * Tekst til en placering, så klasseplacering og BIK-placering ikke kan forveksles.
 * placementLabel(1)                     -> "1. i klassen"
 * placementLabel(1, PLACEMENT_KIND.SEX) -> "BIK 1"
 */
export function placementLabel(place, kind = PLACEMENT_KIND.CLASS) {
    if (!place) return '';
    return kind === PLACEMENT_KIND.SEX ? `BIK ${place}` : `${place}. i klassen`;
}
