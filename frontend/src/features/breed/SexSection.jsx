import Accordion from '../../components/Accordion';
import EstimatedDogRow from '../ring/EstimatedDogRow.jsx';
import { CLASS_LABELS, SEX_LABELS, toDogRow } from './breedEntryMapper';

// "Hanner" / "Tæver" + én accordion pr. klasse.
// Rækkerne er de samme som på ringsiden; estimater og følg kommer fra RingContext.
export default function SexSection({ sex, classes }) {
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
                    <ul className="dog-list">
                        {cls.dogs.map(toDogRow).map(dog => (
                            <EstimatedDogRow key={dog.entryId ?? dog.id} dog={dog} ringStart={dog.ringStart} />
                        ))}
                    </ul>
                </Accordion>
            ))}
        </section>
    );
}
