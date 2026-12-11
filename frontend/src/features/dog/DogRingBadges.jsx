import RingBadge from '../../components/badge/RingBadge.jsx';

/**
 * Viser hvilke ringe hunden er tilmeldt (fra `dogShowingDTOList`).
 * `ringName` på hver showing er ringens navn, fx "Ring 4".
 *
 * Bemærk: DTO'en indeholder kun showings, hvor hunden endnu ikke er
 * bedømt på dagen — derfor er listen tom for helt færdigbedømte hunde.
 * Vi fjerner duplikater, så samme ring ikke vises flere gange.
 */
export default function DogRingBadges({ showings = [] }) {
    const rings = [
        ...new Set(
            showings
                .filter(Boolean)
                .map(s => s.ringName)
                .filter(Boolean)
        ),
    ];

    if (rings.length === 0) return null;

    return (
        <div className="dog-page__rings">
            {rings.map(ring => (
                <RingBadge key={ring} label={ring} />
            ))}
        </div>
    );
}