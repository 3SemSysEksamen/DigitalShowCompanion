import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow.jsx';
import TimeBadge from '../../components/badge/TimeBadge.jsx';
import { useRingContext } from '../../context/RingContext.jsx';
import { formatClock, formatClockWithDuration } from '../../utils/time';
import { parseIsoDuration } from '../../utils/duration';
import { isClassWinner } from '../results/winners';

// EntryEstimate -> "HH:MM", eller null hvis der ikke er noget estimat
function estimatedClock(ringStart, estimate) {
    if (!estimate?.estimatedStart) return null;
    return formatClockWithDuration(ringStart, parseIsoDuration(estimate.estimatedStart));
}

export default function ClassAccordion({ ringStart, ringClass }) {
    const { dogClass, plannedStart, dogs } = ringClass;
    const { getEstimate, followedIds, onToggleFollow } = useRingContext();

    const classEstimate = estimatedClock(ringStart, getEstimate(dogs[0]?.entryId));

    const trailing = plannedStart ? (
        <div className="accordion-trailing">
            <TimeBadge
                planned={formatClock(plannedStart)}
                estimated={classEstimate}
                isJudged={false}
            />
        </div>
    ) : null;

    function renderDog(dog) {
        const estimate = getEstimate(dog.entryId);
        const estimatedEntrance = estimatedClock(ringStart, estimate);

        return (
            <DogRow
                key={dog.entryId ?? dog.id}
                dog={dog}
                estimate={estimatedEntrance ? { ...estimate, estimatedEntrance } : null}
                isFollowing={followedIds.has(dog.id)}
                onToggleFollow={onToggleFollow}
                winnerLabel={isClassWinner(dog) ? 'Klassevinder' : null}
            />
        );
    }

    return (
        <Accordion title={dogClass} trailing={trailing} defaultOpen={dogs.length > 0}>
            {dogs.length === 0 ? (
                <p className="text-muted dog-list__empty" style={{ padding: '15px' }}>
                    Ingen hunde tilmeldt
                </p>
            ) : (
                <ul className="dog-list">
                    {dogs.map(renderDog)}
                </ul>
            )}
        </Accordion>
    );
}