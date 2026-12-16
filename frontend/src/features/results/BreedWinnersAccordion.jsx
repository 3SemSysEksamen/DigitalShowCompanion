import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import { DOG_ROW_CONTEXT } from '../../components/dogRowMarkers.js';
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
                            isWinner
                            // BIR/BIM står allerede som badge – kun baby/hvalp får tekst over navnet
                            winnerLabel={type === 'BIR' || type === 'BIM' ? undefined : label}
                            context={DOG_ROW_CONTEXT.BREED}
                        />
                    ))}
                </ul>
            </Accordion>
        </section>
    );
}
