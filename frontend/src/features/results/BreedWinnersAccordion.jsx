import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import { getBreedWinners } from './winners';

// Racens vindere (BIR, BIM, bedste baby/hvalp) under "Hanner" og "Tæver".
// Skjules indtil mindst én af præmierne er uddelt.
export default function BreedWinnersAccordion({ classes, followedIds, onToggleFollow }) {
    const winners = getBreedWinners(classes);
    if (winners.length === 0) return null;

    return (
        <section className="winners-accordion">
            <Accordion title="BIR og BIM" trailing="Racens vindere" defaultOpen={true}>
                <ul className="dog-list winners-list">
                    {winners.map(({ type, label, dog }) => (
                        <DogRow
                            key={type}
                            dog={dog}
                            isFollowing={followedIds.has(dog.id)}
                            onToggleFollow={onToggleFollow}
                            winnerLabel={label}
                        />
                    ))}
                </ul>
            </Accordion>
        </section>
    );
}
