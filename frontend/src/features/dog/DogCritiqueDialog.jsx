import Dialog from '../../components/Dialog.jsx';

/**
 * "Se bedømmelse"-knap med tilhørende dialog.
 *
 * Renderer intet, hvis der ikke er mindst én bedømmelse med kritik —
 * så hunden ikke får en tom knap.
 */
export default function DogCritiqueDialog({ judgings = [] }) {
    const critiques = judgings.filter(Boolean).filter(j => j.critique);
    if (critiques.length === 0) return null;

    return (
        <Dialog
            title="Bedømmelse"
            className="critique-dialog"
            trigger={
                <button type="button" className="btn btn--outline">
                    Se bedømmelse
                </button>
            }
        >
            <ul className="critique-dialog__list">
                {critiques.map((j, i) => (
                    <li key={i}>
                        <time dateTime={j.judgedAt}>
                            Bedømt kl{' '}
                            {new Date(j.judgedAt).toLocaleTimeString('da-DK', {
                                hour: '2-digit',
                                minute: '2-digit',
                            })}
                        </time>
                        <p>{j.critique}</p>
                    </li>
                ))}
            </ul>
        </Dialog>
    );
}