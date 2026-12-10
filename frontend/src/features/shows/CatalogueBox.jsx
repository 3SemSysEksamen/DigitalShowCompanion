import { useState } from 'react';
import { formatShortDay } from '../../utils/formatDate';

export default function CatalogueBox({ showDays }) {
    const today = new Date().toLocaleDateString("sv-SE");

    // Kataloget for en dag er offentliggjort fra selve dagen
    const publishedDays = showDays.filter(day => day.date <= today);

    // Vælg dagens dato, hvis den findes, ellers den seneste offentliggjorte dag
    const [selectedDayId, setSelectedDayId] = useState(
        publishedDays.find(day => day.date === today)?.id ?? publishedDays.at(-1)?.id
    );
    const [open, setOpen] = useState(false);

    // Før udstillingen: ingen knap, bare en forklaring
    if (publishedDays.length === 0) {
        return (
            <aside className="catalogue-box" aria-label="Katalog">
                <h2>Katalog</h2>
                <p>Kataloget offentliggøres på udstillingsdagen.</p>
            </aside>
        );
    }

    const isFinished = showDays.every(day => day.date < today);

    return (
        <aside className="catalogue-box" aria-label="Katalog">
            <h2>Katalog</h2>

            <button type="button" className="btn catalogue-box__toggle"
                    aria-expanded={open}
                    onClick={() => setOpen(o => !o)}>
                {isFinished ? "Se katalog og resultater" : "Se katalog"}
            </button>

            {open && (
                <div className="catalogue-box__panel">
                    {publishedDays.length > 1 && (
                        <>
                            <p className="catalogue-box__step">1. Vælg dag</p>
                            <div className="catalogue-box__days" role="group" aria-label="Vælg dag">
                                {publishedDays.map(day => (
                                    <button key={day.id} type="button"
                                            className={day.id === selectedDayId ? "tabs__tab tabs__tab--active" : "tabs__tab"}
                                            aria-pressed={day.id === selectedDayId}
                                            onClick={() => setSelectedDayId(day.id)}>
                                        {formatShortDay(day.date)}
                                    </button>
                                ))}
                            </div>
                        </>
                    )}

                    <p className="catalogue-box__step">Vælg visning</p>
                    <a href={`#/showday/${selectedDayId}/groups`} className="catalogue-box__link">Grupper og racer</a>
                    <a href={`#/showday/${selectedDayId}/rings`} className="catalogue-box__link">Ringe</a>
                </div>
            )}
        </aside>
    );
}