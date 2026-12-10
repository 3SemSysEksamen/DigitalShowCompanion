import { useEffect, useState } from "react";
import DogCard from "../components/DogCard.jsx";
// ÆNDRET: bruger den fælles CURRENT_USER_ID fra utils/currentUser.js
import { getFollowedDog, unfollowDog } from "../api/UserApi.js";
import { CURRENT_USER_ID } from "../utils/currentUser.js";
import ErrorMessage from "../components/ErrorMessage.jsx";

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
                setDogs(data);
            } catch (err) {
                console.error(err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        loadDogs();
    }, []);

    async function handleUnfollow(dog) {
        setMessage(null);
        setActionError(null);
        try {
            await unfollowDog(CURRENT_USER_ID, dog.id);
            setDogs(dogs.filter((d) => d.id !== dog.id));
            setMessage(`Du følger ikke længere ${dog.name}.`);
        } catch (err) {
            console.error(err);
            setActionError({ error: err, dogName: dog.name });
        }
    }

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

            <div className="dog-grid">
                {dogs.map((dog) => (
                    <DogCard key={dog.id} dog={dog} onUnfollow={handleUnfollow} />
                ))}
            </div>
        </section>
    );
}