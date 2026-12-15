import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import { getSexWinners } from './winners';
import './results.css';

const TITLES = { M: 'Bedste han', F: 'Bedste tæve' };

// "Bedste han" / "Bedste tæve": BIK 1-4 for kønnet. Skjules indtil BIK er bedømt.
export default function SexWinnersAccordion({ sex, classes, followedIds, onToggleFollow }) {
    const winners = getSexWinners(classes);
    if (winners.length === 0) return null;

    return (
        <div className="winners-accordion">
            <Accordion title={TITLES[sex] ?? sex} trailing="BIK 1-4" defaultOpen={true}>
                <ul className="dog-list winners-list">
                    {winners.map(dog => (
                        <DogRow
                            key={dog.id}
                            dog={dog}
                            isFollowing={followedIds.has(dog.id)}
                            onToggleFollow={onToggleFollow}
                            winnerLabel={dog.sexPlacement === 1 ? TITLES[sex] : null}
                        />
                    ))}
                </ul>
            </Accordion>
        </div>
    );
}
