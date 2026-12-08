import Accordion from '../../components/Accordion';
import DogSummaryRow from '../../components/DogSummaryRow.jsx';
import { CLASS_LABELS, SEX_LABELS, toDogRow } from './breedEntryMapper';

// "Hanner" / "Tæver" + én accordion pr. klasse.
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
                            <DogSummaryRow
                                key={dog.id}
                                dog={toDogRow(dog)}
                                isFollowing={followedIds.has(dog.id)}
                                onToggleFollow={onToggleFollow}
                            />
                        ))}
                    </div>
                </Accordion>
            ))}
        </section>
    );
}
