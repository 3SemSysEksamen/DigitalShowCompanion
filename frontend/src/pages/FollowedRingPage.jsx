
import { useEffect, useState } from "react";
import { getFollowedRings, unfollowRing } from "../api/UserApi.js";
import FollowButton from "../components/FollowButton.jsx";
import ErrorMessage from "../components/ErrorMessage.jsx";
import FollowNavigation from "../components/FollowNavigation.jsx";

const REFRESH_INTERVAL = 60000;

export default function FollowedRingPage() {
    const [rings, setRings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState(null);
    const [actionError, setActionError] = useState(null);

    useEffect(() => {
        async function loadRings() {
            try {
                const data = await getFollowedRings();
                setRings(data);
                setError(null);
            } catch (err) {
                console.error("Fejl ved hentning af fulgte ringe:", err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }

        loadRings();

        const intervalId = setInterval(loadRings, REFRESH_INTERVAL);
        return () => clearInterval(intervalId);
    }, []);

    async function handleUnfollow(ring) {
        setMessage(null);
        setActionError(null);

        if (!window.confirm(
            `Er du sikker på, at du vil stoppe med at følge ${ring.ringName}?`
        )) {
            return;
        }


        try {
            await unfollowRing(ring.id);

            setRings(previous =>
                previous.filter(r => r.id !== ring.id)
            );

            setMessage(`Du følger ikke længere ${ring.ringName}.`);
        } catch (err) {
            console.error("Fejl ved stop af ring-følge:", err);
            setActionError({ error: err, ringName: ring.ringName });
        }
    }

    // Backendens datoformat er yyyy-MM-dd.
    const today = new Date().toLocaleDateString("sv-SE");

    const activeRings = rings.filter(
        ring => ring.date && ring.date >= today
    );

    const previousRings = rings.filter(
        ring => !ring.date || ring.date < today
    );

    function formatDate(dateString) {
        if (!dateString) return "Ukendt dato";

        const date = new Date(`${dateString}T12:00:00`);

        if (Number.isNaN(date.getTime())) {
            return dateString;
        }

        return new Intl.DateTimeFormat("da-DK", {
            weekday: "long",
            day: "numeric",
            month: "long",
            year: "numeric"
        }).format(date);
    }

    function renderRings(ringList) {
        return (
            <div className="ring-grid">
                {ringList.map(ring => (
                    <article className="ring-card" key={ring.id}>
                        <div className="ring-card__actions">
                            <FollowButton
                                isFollowing={true}
                                onClick={() => handleUnfollow(ring)}
                            />
                        </div>

                        <header className="ring-card__header">
                            <h3 className="ring-card__title">
                                {ring.ringName}
                            </h3>
                            <p>{formatDate(ring.date)}</p>
                        </header>
                    </article>
                ))}
            </div>
        );
    }

    return (
        <section className="followed-page">
            <FollowNavigation active="rings" />

            {loading && <p>Henter ringe...</p>}

            <ErrorMessage
                title="Kunne ikke hente de ringe, du følger"
                error={error}
            />

            <ErrorMessage
                title={`Kunne ikke stoppe med at følge ${actionError?.ringName}`}
                error={actionError?.error}
                onDismiss={() => setActionError(null)}
            />

            {!loading && !error && rings.length === 0 && (
                <p>Du følger ingen ringe endnu.</p>
            )}

            {message && (
                <p className="followed-page__message">{message}</p>
            )}

            {activeRings.length > 0 && (
                <div className="followed-page__section followed-page__section--active">
                    <h2 className="followed-page__heading">
                        Kommende ringe
                    </h2>
                    {renderRings(activeRings)}
                </div>
            )}

            {previousRings.length > 0 && (
                <div className="followed-page__section">
                    {renderRings(previousRings)}
                </div>
            )}
        </section>
    );
}
