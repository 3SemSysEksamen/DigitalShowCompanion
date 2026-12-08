import { formatClock } from '../../utils/time';

// Fra backend: RingDetailsDTO: judgesInRing og location (RingLocationDTO)
export default function RingHeader({ ring }) {
    // defensiv guard — hvis judgesInRing er null/undefined
    // (fx fra en stub eller et nyt endpoint), crasher vi ikke.
    const judgeNames = (ring.judgesInRing ?? [])
        .map(judge => judge.name)
        .join(', ');

    return (
        <header className="ring-header">
            <h1>{ring.ringName}</h1>
            {judgeNames && <p className="text-muted">Dommer: {judgeNames}</p>}
            <p className="ring-header__meta">
                <span className="badge badge--light">Start kl {formatClock(ring.plannedStart)}</span>
                <span className="badge badge--primary">{ring.location.ringLocationName}</span>
            </p>
        </header>
    );
}