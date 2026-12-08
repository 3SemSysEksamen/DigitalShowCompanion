import { useEffect, useState } from 'react';
import { getShowPage } from '../api/ShowApi';
import { SHOW_TYPE_LABELS } from '../utils/showTypes';
import { formatDateRange, formatLongDate } from '../utils/formatDate';

export default function ShowDetailsPage({ showId }) {
    const [show, setShow] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        async function fetchShow() {
            try {
                setLoading(true);
                setError(null);
                const data = await getShowPage(showId);
                setShow(data);
            } catch (err) {
                console.error("Fejl ved hentning af udstilling:", err);
                setError(err.status === 404
                    ? "Udstillingen findes ikke."
                    : "Kunne ikke hente udstillingen fra serveren.");
            } finally {
                setLoading(false);
            }
        }
        fetchShow();
    }, [showId]); // hent igen, hvis man går til en anden udstilling

    if (loading) return <p>Henter udstilling...</p>;
    if (error) return <p>{error} <a href="#/shows">Tilbage til udstillinger</a></p>;

    const address = show.venueAddress;
    const org = show.organisation;

    return (
        <article className="show-details">
            <a href="#/shows" className="show-details__back">← Alle udstillinger</a>

            {/* Velkomst */}
            <header className="show-details__hero">
                <p className="show-details__kicker">Velkommen til</p>
                <h1>{show.name}</h1>
                <p className="text-muted">
                    {formatDateRange(show.startDate, show.endDate)}
                    {show.venueName && ` · ${show.venueName}`}
                    {` · ${SHOW_TYPE_LABELS[show.showType] ?? show.showType}`}
                </p>
            </header>

            {/* Katalog pr. dag */}
            <section className="show-details__section">
                <h2>Katalog</h2>
                {show.showDays.map(day => (
                    <div key={day.id} className="show-details__day">
                        <h3>{formatLongDate(day.date)}</h3>
                        {day.description && <p className="text-muted">{day.description}</p>}
                        <div className="show-details__buttons">
                            <a href={`#/show-day/${day.id}/groups`} className="btn">Grupper</a>
                            <a href={`#/show-day/${day.id}/breeds`} className="btn">Racer</a>
                            <a href={`#/show-day/${day.id}/rings`} className="btn">Ringe</a>
                        </div>
                    </div>
                ))}
            </section>

            {/* Beskrivelse af dagen */}
            {show.infoPosts.length > 0 && (
                <section className="show-details__section">
                    <h2>Om dagen</h2>
                    {show.infoPosts.map((post, i) => (
                        <article key={i} className="show-details__post">
                            <h3>{post.title}</h3>
                            <p>{post.body}</p>
                        </article>
                    ))}
                </section>
            )}

            {/* Praktisk info */}
            <section className="show-details__section">
                <h2>Praktisk info</h2>
                <dl className="show-details__facts">
                    {address && (
                        <>
                            <dt>Adresse</dt>
                            <dd>
                                {show.venueName}<br />
                                {address.address}<br />
                                {address.postalCode} {address.city}
                            </dd>
                        </>
                    )}
                    {org && (
                        <>
                            <dt>Arrangør</dt>
                            <dd>
                                {org.name}
                                {org.contact && <><br />{org.contact}</>}
                                {org.phone && <><br />{org.phone}</>}
                                {org.link && <><br /><a href={org.link} target="_blank" rel="noreferrer">{org.link}</a></>}
                            </dd>
                        </>
                    )}
                </dl>
            </section>
        </article>
    );
}