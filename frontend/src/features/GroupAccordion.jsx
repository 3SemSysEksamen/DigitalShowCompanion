import Accordion from '../components/Accordion';
import BreedCard from '../components/BreedCard';
import { useShowDayId } from '../context/ShowDayContext.jsx'; // <-- NYT

export default function GroupAccordion({ group, defaultOpen = false }) {
    const showDayId = useShowDayId(); // Henter ID'et fra URL'en (f.eks. 7)
    const title = `Gruppe ${group.groupNumber} - ${group.groupName}`;

    return (
        <Accordion title={title} defaultOpen={defaultOpen}>
            <div className="breed-grid">
                {group.breeds.map(breed => (
                    // Wrap BreedCard i et <a> tag
                    <a
                        key={breed.id}
                        href={`#/showday/${showDayId}/breed/${breed.id}`}
                        style={{ textDecoration: 'none', color: 'inherit' }} // Bevar det originale look
                    >
                        <BreedCard breed={breed} />
                    </a>
                ))}
            </div>
        </Accordion>
    );
}