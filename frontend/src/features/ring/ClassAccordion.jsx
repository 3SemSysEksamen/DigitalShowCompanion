import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow.jsx';
import TimeBadge from '../../components/TimeBadge';
import { formatClock, formatClockWithDuration } from '../../utils/time';

export default function ClassAccordion({ ringStart, ringClass, estimatesByEntryId = {} }) {
    const { dogClass, plannedStart, dogs } = ringClass;

    // Find den første hunds estimate for at beregne starttiden for klassen
    const firstDogId = dogs.length > 0 ? (dogs[0].id ?? dogs[0].dogId) : null;
    const firstDogEstimate = firstDogId ? estimatesByEntryId[firstDogId] : null;

    // Hvis vi har et estimate, oversæt duration-offset til et klokkeslæt
    const estimatedClassStart = firstDogEstimate
        ? formatClockWithDuration(ringStart, firstDogEstimate.baselineStart)
        : null;

    // Render timebadge i headeren
    const trailing = plannedStart ? (
        <div className="accordion-trailing">
            <TimeBadge
                planned={formatClock(plannedStart)}
                estimated={estimatedClassStart}
                isJudged={false} // Vi viser ikke "Bedømt kl" for hele klassen, kun for hunden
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
                        const estimate = estimatesByEntryId[dogId];

                        // Oversæt duration-offset til et klokkeslæt for hunden
                        const formattedEstimate = estimate && ringStart ? {
                            ...estimate,
                            estimatedEntrance: formatClockWithDuration(ringStart, estimate.estimatedStart)
                        } : null;

                        return (
                            <DogRow
                                key={dogId}
                                dog={dog}
                                estimate={formattedEstimate}
                            />
                        );
                    })}
                </ul>
            )}
        </Accordion>
    );
}