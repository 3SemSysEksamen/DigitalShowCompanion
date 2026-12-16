import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import { DOG_ROW_CONTEXT } from '../../components/dogRowMarkers.js';
import { getSexWinners } from './winners';

const TITLES = { M: 'Bedste han', F: 'Bedste tæve' };

// "Bedste han" / "Bedste tæve": BIK 1-4 for kønnet. Skjules indtil BIK er bedømt.
// uppercase: ringsiden viser klasserne med store bogstaver (JUNIOR ...), så overskriften følger med.
export default function SexWinnersAccordion({ sex, classes, followedIds, onToggleFollow, uppercase = false }) {
    const winners = getSexWinners(classes);
    if (winners.length === 0) return null;
    const title = TITLES[sex] ?? sex;

    return (
        <div className="winners-accordion">
            <Accordion title={uppercase ? title.toUpperCase() : title} trailing="BIK 1-4" defaultOpen={true}>
                <ul className="dog-list winners-list">
                    {winners.map(dog => (
                        <DogRow
                            key={dog.id}
                            dog={dog}
                            isFollowing={followedIds.has(dog.id)}
                            onToggleFollow={onToggleFollow}
                            context={DOG_ROW_CONTEXT.SEX}
                        />
                    ))}
                </ul>
            </Accordion>
        </div>
    );
}
