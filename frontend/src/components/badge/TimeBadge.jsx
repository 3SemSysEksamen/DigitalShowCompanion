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

    const toMinutes = (hhmm) => {
        if (!hhmm) return null;
        const [h, m] = hhmm.split(':').map(Number);
        return h * 60 + m;
    };

    const displayPlanned = formatClock(planned);
    const displayEstimated = estimated ? formatClock(estimated) : null;

    const plannedMin = toMinutes(displayPlanned);
    const estimatedMin = toMinutes(displayEstimated);
    const delta = (plannedMin != null && estimatedMin != null) ? estimatedMin - plannedMin : 0;

    const isDelayed = delta >= 1;   // minute resolution, so 30 s thresholds are meaningless
    const isAhead   = delta <= -1;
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