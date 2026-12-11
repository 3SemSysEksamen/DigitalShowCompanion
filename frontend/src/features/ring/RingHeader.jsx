import { formatClock } from '../../utils/time';
import TimeBadge from '../../components/badge/TimeBadge.jsx';

export default function RingHeader({ ring }) {
    const judgeNames = (ring.judgesInRing ?? [])
        .map(judge => judge.name)
        .join(', ');

    return (
        <header className="ring-header">
            <h1>{ring.ringName}</h1>
            {judgeNames && <p className="text-muted">Dommer: {judgeNames}</p>}
            <p className="ring-header__meta">
                {/* NYT: TimeBadge i stedet for statisk badge */}
                <TimeBadge
                    planned={formatClock(ring.plannedStart)}
                    className="badge badge--light"
                />
                <span className="badge badge--primary">{ring.location.ringLocationName}</span>
            </p>
        </header>
    );
}