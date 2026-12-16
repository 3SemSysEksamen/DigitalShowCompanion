import { Link } from 'react-router';
import { useShowDayId } from '../../context/ShowDayContext.jsx';

export default function RingBadge({ label, ringName, ringId }) {
    const showDayId = useShowDayId();

    // 1. Did the caller pass ringName instead of label? Use it.
    const displayLabel = label || ringName || '';

    // 2. Safely extract the number.
    // Matches "4" from "Ring 4", "RING 4", "ring 4 " etc.
    let finalRingId = ringId;

    if (!finalRingId && displayLabel) {
        const match = String(displayLabel).match(/(\d+)/); // finds the FIRST number
        if (match) {
            finalRingId = match[1];
        }
    }

    const canLink = Boolean(showDayId && finalRingId);

    // 3. Fallback if we can't build a link
    if (!canLink) {
        return <span className="ring-badge">{displayLabel}</span>;
    }

    // 4. Render the link
    return (
        <Link
            to={`/showday/${showDayId}/ring/${finalRingId}`}
            className="ring-badge ring-badge--link"
            aria-label={`Gå til ${displayLabel}`}
        >
            {displayLabel}
        </Link>
    );
}