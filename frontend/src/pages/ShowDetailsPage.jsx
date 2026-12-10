import { useEffect, useState } from 'react';
import { getShowPage } from '../api/ShowApi';
import { SHOW_TYPE_LABELS } from '../utils/showTypes';
import { formatDateRange, formatLongDate } from '../utils/formatDate';
import Accordion from "../components/Accordion.jsx";
import CatalogueBox from "../features/shows/CatalogueBox.jsx";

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

    const mapsUrl = address &&
        `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(
            `${show.venueName}, ${address.address}, ${address.postalCode} ${address.city}`)}`;

    return (
        <article className="show-details">
            <a href="#/shows" className="show-details__back">← Alle udstillinger</a>

            <header className="show-hero">
                <div className="show-hero__text">
                    <p className="show-hero__kicker">Velkommen til</p>
                    <h1>{show.name}</h1>
                    <p>
                        {formatDateRange(show.startDate, show.endDate)}
                        {show.venueName && ` · ${show.venueName}`}
                        {` · ${SHOW_TYPE_LABELS[show.showType] ?? show.showType}`}
                    </p>
                </div>
            </header>

            <div className="show-details__layout">
                <CatalogueBox showDays={show.showDays}/>

                <div className="show-details__main">
                    <section className="show-details__section">
                        <h2>Om dagen</h2>
                        {show.showDays.map(day => day.description && (
                            <div key={day.id} className="show-details__post">
                                <h3>{formatLongDate(day.date)}</h3>
                                <p>{day.description}</p>
                            </div>
                        ))}
                        {show.infoPosts.map((post, i) => (
                            <div key={i} className="show-details__post">
                                <h3>{post.title}</h3>
                                <p>{post.body}</p>
                            </div>
                        ))}
                    </section>

                    {address && (
                        <Accordion title="Praktiske oplysninger">
                            <dl className="show-details__facts">
                                <dt>Adresse</dt>
                                <dd>
                                    {show.venueName}<br/>
                                    {address.address}<br/>
                                    {address.postalCode} {address.city}<br/>
                                    <a href={mapsUrl} target="_blank" rel="noreferrer">Vis rute på kort</a>
                                </dd>
                            </dl>
                        </Accordion>
                    )}

                    {org && (
                        <Accordion title="Arrangør og kontakt">
                            <p>
                                {org.name}
                                {org.contact && <><br/>{org.contact}</>}
                                {org.phone && <><br/><a href={`tel:${org.phone}`}>{org.phone}</a></>}
                                {org.link && <><br/><a href={org.link} target="_blank"
                                                       rel="noreferrer">{org.link}</a></>}
                            </p>
                        </Accordion>
                    )}
                </div>
            </div>
        </article>
    );
}
