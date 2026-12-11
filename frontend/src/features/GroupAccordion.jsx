import Accordion from '../components/Accordion';
import BreedCard from '../components/cards/BreedCard.jsx';

export default function GroupAccordion({ group, defaultOpen = false }) {
    const title = `Gruppe ${group.groupNumber} - ${group.groupName}`;

    return (
        <Accordion title={title} defaultOpen={defaultOpen}>
            <div className="breed-grid">
                {group.breeds.map(breed => (
                     <BreedCard key={breed.id} breed={breed} />
                ))}
            </div>
        </Accordion>
    );
}