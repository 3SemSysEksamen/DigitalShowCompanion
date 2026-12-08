import { formatClock } from '../../utils/time';

export default function RingHeader({ ring }) {
    const judgeNames = ring.judges.map(j => j.name).join(', ');

    return (
        <header className="ring-header">
            <h1>{ring.ringName}</h1>
            {judgeNames && <p className="text-muted">Dommer: {judgeNames}</p>}
            <p className="ring-header__meta">
                <span className="badge badge--light">Start kl {formatClock(ring.plannedStart)}</span>
                <span className="badge badge--primary">{ring.location}</span>
            </p>
        </header>
    );
}