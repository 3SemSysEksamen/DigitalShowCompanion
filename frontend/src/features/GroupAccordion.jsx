import Accordion from '../components/Accordion';
import BreedCard from '../components/BreedCard';

export default function GroupAccordion({ group, defaultOpen = false }) {
    const title = `Gruppe ${group.groupNumber} - ${group.groupName}`;

    return (
        <Accordion title={title} defaultOpen={defaultOpen}>
            <a
                key={breed.id}
                href={`#/showday/${showDayId}/breed/${breed.id}`}
                style={{ textDecoration: 'none', color: 'inherit' }}
            >
                <BreedCard breed={breed} />
            </a>
        </Accordion>
    );
}