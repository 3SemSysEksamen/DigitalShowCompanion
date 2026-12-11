import Badge from '../../components/Badge.jsx';
import DogCritiqueDialog from './DogCritiqueDialog.jsx';

/**
 * Én række i historik-accordion'en.
 * Viser klasse/ring, dommer, præmiering og kritik-knap.
 */
export default function DogHistoryRow({ judging }) {
    // Vi bruger DogCritiqueDialog som en knap.
    // Hvis der ikke er kritik, returnerer den null, og der vises ingen knap.
    const hasCritique = Boolean(judging.critique);

    return (
        <li className="dog-history-row">
            <div className="dog-history-row__meta">
                <span className="dog-history-row__class">
                    {judging.ringName ?? 'Klasse'} {/* Fx "Ring 4" */}
                </span>
                <span className="dog-history-row__judge text-muted">
                    Dommer: {judging.judgeName ?? 'Ukendt'}
                </span>
            </div>

            <div className="dog-history-row__result">
                {judging.grade && <Badge type={judging.grade} />}
                {judging.hasCk && <Badge type="CK">CK</Badge>}

                {/* Vi genbruger dialogen, men kan style trigger-knappen mindre */}
                {hasCritique && (
                    <div className="dog-history-row__action">
                        <DogCritiqueDialog judgings={[judging]} />
                    </div>
                )}
            </div>
        </li>
    );
}