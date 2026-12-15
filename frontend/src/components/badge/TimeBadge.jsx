// badge/TimeBadge.jsx
import { formatClock, formatJudgedTime } from '../../utils/time.js';

// Planens lokale tid som ISO datetime ("2026-11-07T12:10:00") eller tid ("12:10:00") -> "12:10".
// Bruges IKKE til judgedAt, som er et UTC-tidsstempel (se formatJudgedTime).
const toClock = (value) => {
    if (!value) return null;
    return value.includes('T') ? value.split('T')[1].slice(0, 5) : formatClock(value);
};

const toMinutes = (hhmm) => {
    if (!hhmm) return null;
    const [h, m] = hhmm.split(':').map(Number);
    return h * 60 + m;
};

// Positive = late, negative = ahead, 0 = on time (or unknown)
function shiftInMinutes(planned, actual) {
    const p = toMinutes(planned);
    const a = toMinutes(actual);
    return p == null || a == null ? 0 : a - p;
}

function Shifted({ planned, actual, delta }) {
    return (
        <>
            Kl <s>{planned}</s> <span className={delta > 0 ? 'text-red' : 'text-green'}>{actual}</span>
        </>
    );
}

export default function TimeBadge({ planned, estimated, actual, isJudged, judgedAt, className = '' }) {
    const cls = `time-badge text-muted ${className}`.trim();
    const displayPlanned = toClock(planned);
    const displayActual = toClock(isJudged ? actual : estimated);
    const delta = shiftInMinutes(displayPlanned, displayActual);

    // Judged, but we don't know when the dog entered: fall back to when it was judged
    if (isJudged && (!displayActual || !displayPlanned)) {
        // judgedAt er et UTC-tidsstempel og skal vises i dansk tid
        const judgedTime = formatJudgedTime(judgedAt);
        if (!judgedTime) return null;
        return (
            <span className={cls}>
                Bedømt kl <time dateTime={judgedAt}>{judgedTime}</time>
            </span>
        );
    }

    if (!displayPlanned) return null;

    return (
        <span className={cls}>
            {delta !== 0
                ? <Shifted planned={displayPlanned} actual={displayActual} delta={delta} />
                : <>Kl {displayPlanned}</>}
            {isJudged && ' · Bedømt'}
        </span>
    );
}