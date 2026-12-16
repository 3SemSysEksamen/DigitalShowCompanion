import Accordion from '../../components/Accordion';
import EstimatedDogRow from './EstimatedDogRow.jsx';
import TimeBadge from '../../components/badge/TimeBadge.jsx';
import { useRingContext } from '../../context/RingContext.jsx';
import { estimatedClock, formatClock } from '../../utils/time';

export default function ClassAccordion({ ringStart, ringClass }) {
    const { dogClass, plannedStart, dogs } = ringClass;
    const { getEstimate } = useRingContext();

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
        return <EstimatedDogRow key={dog.entryId ?? dog.id} dog={dog} ringStart={ringStart} />;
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