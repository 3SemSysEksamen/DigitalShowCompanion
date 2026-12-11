import { useEffect, useState } from "react";
import DogCard from "../components/DogCard.jsx";
import { getFollowedDog, unfollowDog } from "../api/UserApi.js";
import { CURRENT_USER_ID } from "../utils/currentUser.js";
import ErrorMessage from "../components/ErrorMessage.jsx";

const REFRESH_INTERVAL = 60000; // = 1 min.

export default function FollowedDogPage() {
    const [dogs, setDogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState(null);
    const [actionError, setActionError] = useState(null);

    useEffect(() => {
        async function loadDogs() {
            try {
                const data = await getFollowedDog(CURRENT_USER_ID);
                setDogs(data); setError(null);
            } catch (err) {
                console.error(err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        loadDogs();

        // hent igen hvert minut, så bedømmelser og awards dukker op i løbet af dagen
        const intervalId = setInterval(loadDogs, REFRESH_INTERVAL);

        // oprydning. Når man forlader siden, stopper vi med at hente.
        return () => clearInterval(intervalId);

    }, []);

    async function handleUnfollow(dog) {
        setMessage(null);
        setActionError(null);
        if (!window.confirm(`Er du sikker på at du vil stoppe med at følge ${dog.name}?`)) return;

        try {
            await unfollowDog(CURRENT_USER_ID, dog.id);
            setDogs(dogs.filter((d) => d.id !== dog.id));
            setMessage(`Du følger ikke længere ${dog.name}.`);
        } catch (err) {
            console.error(err);
            setActionError({ error: err, dogName: dog.name });
        }
    }

    // del hundene op. Aktive = har en udstilling i dag eller senere.
    const activeDogs = dogs.filter((dog) => dog.entry !== null);
    const otherDogs = dogs.filter((dog) => dog.entry === null);

    return (
        <section className="followed-page">
            <div className="tabs">
                <button className="tabs__tab tabs__tab--active">Hunde jeg følger</button>
                <button className="tabs__tab" disabled>Mine hunde</button>
            </div>

            {loading && <p>Henter hunde...</p>}
            <ErrorMessage title="Kunne ikke hente de hunde, du følger" error={error} />
            <ErrorMessage
                title={`Kunne ikke stoppe med at følge ${actionError?.dogName}`}
                error={actionError?.error}
                onDismiss={() => setActionError(null)}
            />
            {!loading && !error && dogs.length === 0 && <p>Du følger ingen hunde endnu.</p>}
            {message && <p className="followed-page__message">{message}</p>}

            {activeDogs.length > 0 && (
                <div className="followed-page__section followed-page__section--active">
                    <h2 className="followed-page__heading">Aktive hunde</h2>
                    <div className="dog-grid">
                        {activeDogs.map((dog) => (
                            <DogCard key={dog.id} dog={dog} onUnfollow={handleUnfollow} />
                        ))}
                    </div>
                </div>
            )}

            {otherDogs.length > 0 && (
                <div className="followed-page__section">
                    <h2 className="followed-page__heading">Øvrige hunde</h2>
                    <div className="dog-grid">
                        {otherDogs.map((dog) => (
                            <DogCard key={dog.id} dog={dog} onUnfollow={handleUnfollow} />
                        ))}
                    </div>
                </div>
            )}
        </section>
    );
}