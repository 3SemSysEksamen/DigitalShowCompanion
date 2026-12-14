import { formatClock } from '../../utils/time.js';

export default function TimeBadge({ planned, estimated, isJudged, judgedAt, className = '' }) {
    // 1. Bedømt
    if (isJudged) {
        if (!judgedAt) return null;
        let displayJudged = judgedAt;
        if (judgedAt.includes('T')) {
            displayJudged = judgedAt.split('T')[1].slice(0, 5);
        } else {
            displayJudged = formatClock(judgedAt);
        }

        return (
            <span className={`time-badge text-muted ${className}`.trim()}>
                Bedømt kl <time dateTime={judgedAt}>{displayJudged}</time>
            </span>
        );
    }

    // 2. Ingen planned tid
    if (!planned) return null;

    const displayPlanned = formatClock(planned);

    // 3. Tjek efter forsinkelse. Vi tvinger dem til samme format (HH:MM) for at undgå falske positiver
    const plannedAt  = planned  ? new Date(planned).getTime()  : null;
    const estimatedAt = estimated ? new Date(estimated).getTime() : null;
    const delta = (plannedAt != null && estimatedAt != null) ? estimatedAt - plannedAt : 0;

    const isDelayed = delta >  30_000;   // more than 30 s late
    const isAhead   = delta < -30_000;   // more than 30 s ahead

    if (isDelayed) {
        return (
            <span className={`time-badge text-muted ${className}`.trim()}>
            Kl <s>{displayPlanned}</s> <span className="text-red">{displayEstimated}</span>
        </span>
        );
    }

    if (isAhead) {
        return (
            <span className={`time-badge text-muted ${className}`.trim()}>
            Kl <s>{displayPlanned}</s> <span className="text-green">{displayEstimated}</span>
        </span>
        );
    }

    // 4. Default
    return (
        <span className={`time-badge text-muted ${className}`.trim()}>
            Kl {displayPlanned}
        </span>
    );
}