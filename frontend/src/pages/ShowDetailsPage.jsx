import { Link } from 'react-router';
import { useEffect, useState } from 'react';
import { getShowPage } from '../api/ShowApi';
import { SHOW_TYPE_LABELS } from '../utils/showTypes';
import { formatDateRange, formatLongDate } from '../utils/formatDate';
import Accordion from "../components/Accordion.jsx";
import CatalogueBox from "../features/shows/CatalogueBox.jsx";
import ErrorMessage from '../components/ErrorMessage.jsx';

// Viser en liste af infoposts. Ligger i filen, fordi kun denne side bruger den.
function PostList({ posts }) {
    return posts.map((post, i) => (
        <div key={i} className="show-details__post">
            <h3>{post.title}</h3>
            <p>{post.body}</p>
        </div>
    ));
}

// Backend sender enum-navnet, frontend oversætter til dansk
const FACILITY_TYPE = { indoor: "indendørs", outdoor: "udendørs" };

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
                setError(err);
            } finally {
                setLoading(false);
            }
        }

        fetchShow();
    }, [showId]); // hent igen, hvis man går til en anden udstilling

    if (loading) return <p>Henter udstilling...</p>;
    if (error) return (
        <ErrorMessage title="Kunne ikke hente udstillingen" error={error}>
            <Link to="/shows">Tilbage til udstillinger</Link>
        </ErrorMessage>
    );

    const address = show.venueAddress;
    const org = show.organisation;

    // Opslagene deles op efter hvilken sektion de hører til
    const byCategory = (category) => show.infoPosts.filter(p => p.category === category);
    const general = byCategory("GENERAL");
    const visit = byCategory("VISIT");
    const entry = byCategory("ENTRY");
    const practical = byCategory("PRACTICAL");

    // Samme faciliteter findes på flere dage. Map med navnet som nøgle fjerner dubletter.
    const facilities = [
        ...new Map(
            show.showDays.flatMap(d => d.facilities).map(f => [f.name, f])
        ).values()
    ];

    const hasProgram = show.showDays.some(d => d.program.length > 0);
    const severalDays = show.showDays.length > 1;

    const mapsUrl = address &&
        `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(
            `${show.venueName}, ${address.address}, ${address.postalCode} ${address.city}`)}`;

    return (
        <article className="show-details">
            <Link to="/shows" className="show-details__back">← Alle udstillinger</Link>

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
                        <PostList posts={general}/>
                    </section>

                    {hasProgram && (
                        <Accordion title="Dagens program" defaultOpen>
                            {show.showDays.map(day => (
                                <div key={day.id} className="program">
                                    {severalDays && <h3>{formatLongDate(day.date)}</h3>}
                                    <ol className="program__list">
                                        {day.program.map(item => (
                                            <li key={item.time + item.title} className="program__item">
                                                <time className="program__time" dateTime={item.time}>
                                                    {item.time.slice(0, 5)}
                                                </time>
                                                <span>{item.title}</span>
                                            </li>
                                        ))}
                                    </ol>
                                </div>
                            ))}
                        </Accordion>
                    )}

                    {visit.length > 0 && (
                        <Accordion title="Besøg udstillingen">
                            <PostList posts={visit}/>
                        </Accordion>
                    )}

                    {entry.length > 0 && (
                        <Accordion title="Tilmelding">
                            <PostList posts={entry}/>
                        </Accordion>
                    )}

                    {(address || facilities.length > 0 || practical.length > 0) && (
                        <Accordion title="Praktiske oplysninger">
                            {address && (
                                <dl className="show-details__facts">
                                    <dt>Adresse</dt>
                                    <dd>
                                        {show.venueName}<br/>
                                        {address.address}<br/>
                                        {address.postalCode} {address.city}<br/>
                                        <a href={mapsUrl} target="_blank" rel="noreferrer">Vis rute på kort</a>
                                    </dd>
                                </dl>
                            )}

                            {facilities.length > 0 && (
                                <>
                                    <h3>Faciliteter</h3>
                                    <ul className="facility-list">
                                        {facilities.map(f => (
                                            <li key={f.name}>
                                                <strong>{f.name}:</strong> {f.location} ({FACILITY_TYPE[f.type] ?? f.type})
                                            </li>
                                        ))}
                                    </ul>
                                </>
                            )}

                            <PostList posts={practical}/>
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
