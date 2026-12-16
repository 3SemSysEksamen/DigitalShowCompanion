import Dialog from './Dialog.jsx';
import { formatJudgedTime } from '../utils/time.js';

export default function DogRowCritique({ critique, judgedAt }) {
    if (!critique) return null;

    // judgedAt (UTC) vises i dansk tid; "Ukendt tid" hvis den mangler
    const displayTime = formatJudgedTime(judgedAt) ?? 'Ukendt tid';

    return (
        <span onClick={(e) => e.stopPropagation()} className="inline-block">
            <Dialog
                title="Bedømmelse"
                className="critique-dialog"
                trigger={
                    <button type="button" className="btn btn--outline">
                        Kritik
                    </button>
                }
            >
                <ul className="critique-dialog__list">
                    <li>
                        <time dateTime={judgedAt}>
                            Bedømt kl {displayTime}
                        </time>
                        <p>{critique}</p>
                    </li>
                </ul>
                {/* Pladsholder: kobles senere til DKK's eksisterende API, som giver link til kritikken som PDF */}
                <div className="critique-dialog__actions">
                    <button
                        type="button"
                        className="btn btn--outline"
                        disabled
                        aria-disabled="true"
                        title="Kommer senere – kobles til DKK's kritik-PDF"
                    >
                        Hent som .pdf
                    </button>
                </div>
            </Dialog>
        </span>
    );
}