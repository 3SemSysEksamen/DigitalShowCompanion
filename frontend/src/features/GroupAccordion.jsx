import { Link } from 'react-router';
import Accordion from '../components/Accordion';
import { useShowDayId } from '../context/ShowDayContext.jsx';
import BreedCard from '../components/cards/BreedCard.jsx';

export default function GroupAccordion({ group, defaultOpen = false }) {
    const showDayId = useShowDayId(); // Henter ID'et fra URL'en (f.eks. 7)
    const title = `Gruppe ${group.groupNumber} - ${group.groupName}`;

    return (
        <Accordion title={title} defaultOpen={defaultOpen}>
            <div className="breed-grid">
                {group.breeds.map(breed => (
                    // Wrap BreedCard i et link
                    <Link
                        key={breed.id}
                        to={`/showday/${showDayId}/breed/${breed.id}`}
                        style={{ textDecoration: 'none', color: 'inherit' }} // Bevar det originale look
                    >
                        <BreedCard breed={breed} />
                    </Link>
                ))}
            </div>
        </Accordion>
    );
}