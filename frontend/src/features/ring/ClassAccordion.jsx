import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow.jsx';
import { formatClock } from '../../utils/time';

export default function ClassAccordion({ ringClass }) {
    const { dogClass, plannedStart, dogs } = ringClass;
    const trailing = plannedStart ? `Start kl ${formatClock(plannedStart)}` : null;

    return (
        <Accordion title={dogClass} trailing={trailing} defaultOpen={dogs.length > 0}>
            {dogs.length === 0
                ? <p className="text-muted dog-list__empty" style={{padding: '15px'}}>Ingen hunde tilmeldt</p>
                : <ul className="dog-list">
                    {dogs.map(dog => <DogRow key={dog.id || dog.dogId} dog={dog} />)}
                </ul>}
        </Accordion>
    );
}