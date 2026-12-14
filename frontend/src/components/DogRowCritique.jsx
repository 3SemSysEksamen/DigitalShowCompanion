import Dialog from './Dialog.jsx';

export default function DogRowCritique({ critique, judgedAt }) {
    if (!critique) return null;

    // Format the time if it exists (fallback to "Ukendt tid" if missing)
    const displayTime = judgedAt
        ? new Date(judgedAt).toLocaleTimeString('da-DK', {
            hour: '2-digit',
            minute: '2-digit',
        })
        : 'Ukendt tid';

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
            </Dialog>
        </span>
    );
}