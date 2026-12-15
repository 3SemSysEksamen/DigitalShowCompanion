import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import { getBreedWinners } from './winners';
import './results.css';

// Racens vindere (BIR, BIM, bedste baby/hvalp) under "Hanner" og "Tæver".
// Skjules indtil mindst én af præmierne er uddelt.
export default function BreedWinnersAccordion({ classes, followedIds, onToggleFollow }) {
    const winners = getBreedWinners(classes);
    if (winners.length === 0) return null;

    return (
        <section className="winners-accordion winners-accordion--breed">
            <Accordion title="BIR og BIM" trailing="Racens vindere" defaultOpen={true}>
                {winners.map(({ type, label, dog }) => (
                    <div key={type} className="winner-entry">
                        <p className="winner-entry__title">{label}</p>
                        <ul className="dog-list winners-list">
                            <DogRow
                                dog={dog}
                                isFollowing={followedIds.has(dog.id)}
                                onToggleFollow={onToggleFollow}
                                winnerLabel={type === 'BIR' || type === 'BIM' ? type : label}
                            />
                        </ul>
                    </div>
                ))}
            </Accordion>
        </section>
    );
}
