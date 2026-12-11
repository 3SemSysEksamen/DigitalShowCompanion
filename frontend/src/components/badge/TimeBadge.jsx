import { formatClock } from '../../utils/time.js';

export default function TimeBadge({ planned, estimated, isJudged, judgedAt, className = '' }) {
    // 1. Bedømt: Håndter både fuld ISO-streng ("2026-11-07T12:10:00") og ren tid ("12:10:00")
    if (isJudged && judgedAt) {
        let displayJudged = judgedAt;

        if (judgedAt.includes('T')) {
            // Træk kun tiden ud fra ISO-strengen (fx "12:10" fra "2026-11-07T12:10:00")
            displayJudged = judgedAt.split('T')[1].slice(0, 5);
        } else {
            // Hvis det bare er en tid, strip sekunderne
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

    // 3. Sikr at vi kun viser "12:00" og ikke "12:00:00"
    const displayPlanned = formatClock(planned);
    const displayEstimated = estimated ? formatClock(estimated) : null;

    // 4. Tjek efter forsinkelse
    const isDelayed = displayEstimated && displayEstimated !== displayPlanned;

    if (isDelayed) {
        return (
            <span className={`time-badge text-muted ${className}`.trim()}>
                Kl <s>{displayPlanned}</s> <span className="text-red">{displayEstimated}</span>
            </span>
        );
    }

    // 5. Default
    return (
        <span className={`time-badge text-muted ${className}`.trim()}>
            Kl {displayPlanned}
        </span>
    );
}