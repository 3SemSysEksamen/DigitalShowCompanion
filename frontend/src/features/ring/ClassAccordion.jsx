import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow.jsx';
import TimeBadge from '../../components/badge/TimeBadge.jsx';
import { formatClock, formatClockWithDuration } from '../../utils/time';
import { parseIsoDuration } from '../../utils/duration';

export default function ClassAccordion({ ringStart, ringClass, estimatesByEntryId, followedIds,
                                           onToggleFollow }) {
    const { dogClass, plannedStart, dogs } = ringClass;

    // Safe lookup helper: works whether estimatesByEntryId is a Map or an Object
    const getEstimate = (id) => {
        if (!id || !estimatesByEntryId) return null;
        if (typeof estimatesByEntryId.get === 'function') {
            return estimatesByEntryId.get(id) ?? null;
        }
        return estimatesByEntryId[id] ?? null;
    };

    const firstDogId = dogs.length > 0 ? (dogs[0].id ?? dogs[0].dogId) : null;
    const firstDogEstimate = getEstimate(firstDogId);


    // Parse ISO-duration → ms, så formatClockWithDuration kan regne på det
    const estimatedClassStart = firstDogEstimate?.baselineStart
        ? formatClockWithDuration(ringStart, parseIsoDuration(firstDogEstimate.baselineStart))
        : null;

    const trailing = plannedStart ? (
        <div className="accordion-trailing">
            <TimeBadge
                planned={formatClock(plannedStart)}
                estimated={estimatedClassStart}
                isJudged={false}
            />
        </div>
    ) : null;

    return (
        <Accordion title={dogClass} trailing={trailing} defaultOpen={dogs.length > 0}>
            {dogs.length === 0 ? (
                <p className="text-muted dog-list__empty" style={{ padding: '15px' }}>
                    Ingen hunde tilmeldt
                </p>
            ) : (
                <ul className="dog-list">
                    {dogs.map(dog => {
                        const dogId = dog.id ?? dog.dogId;
                        const estimate = getEstimate(dogId); // <-- Use helper here too

                        const formattedEstimate = estimate?.estimatedStart
                            ? {
                                ...estimate,
                                estimatedEntrance: formatClockWithDuration(
                                    ringStart,
                                    parseIsoDuration(estimate.estimatedStart),
                                ),
                            }
                            : null;

                        return (
                            <DogRow
                                key={dog.id}
                                dog={dog}
                                estimate={formattedEstimate}
                                isFollowing={followedIds?.has(dog.id)}  // <-- NYT
                                onToggleFollow={onToggleFollow}        // <-- NYT
                            />

                        );

                    })}
                </ul>
            )}
        </Accordion>
    );
}