import Accordion from '../../components/Accordion';
import DogRow from '../../components/DogRow';
import SexWinnersAccordion from '../results/SexWinnersAccordion';
import { isClassWinner } from '../results/winners';
import { CLASS_LABELS, SEX_LABELS } from './breedEntryMapper';

// "Hanner" / "Tæver" + én accordion pr. klasse og til sidst "Bedste han/tæve".
// followedIds + onToggleFollow sendes bare videre ned til rækkerne.
export default function SexSection({ sex, classes, followedIds, onToggleFollow }) {
    return (
        <section className="breed-section">
            <h2>{SEX_LABELS[sex] ?? sex}</h2>

            {classes.map(cls => (
                <Accordion
                    key={cls.dogClass}
                    title={CLASS_LABELS[cls.dogClass] ?? cls.dogClass}
                    trailing={`${cls.dogs.length} ${cls.dogs.length === 1 ? 'hund' : 'hunde'}`}
                    defaultOpen={true}
                >
                    <div className="dog-list">
                        {cls.dogs.map(dog => (
                            <DogRow
                                key={dog.id}
                                dog={dog}
                                isFollowing={followedIds.has(dog.id)}
                                onToggleFollow={onToggleFollow}
                                winnerLabel={isClassWinner(dog) ? 'Klassevinder' : null}
                            />
                        ))}
                    </div>
                </Accordion>
            ))}

            <SexWinnersAccordion
                sex={sex}
                classes={classes}
                followedIds={followedIds}
                onToggleFollow={onToggleFollow}
            />
        </section>
    );
}
