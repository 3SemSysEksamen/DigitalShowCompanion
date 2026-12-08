import { useEffect, useState } from "react";
import DogCard from "../components/DogCard.jsx";
// ÆNDRET: bruger den fælles CURRENT_USER_ID fra utils/currentUser.js
import { getFollowedDog, unfollowDog } from "../api/UserApi.js";
import { CURRENT_USER_ID } from "../utils/currentUser.js";

export default function FollowedDogPage() {
    const [dogs, setDogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState(null);

    useEffect(() => {
        async function loadDogs() {
            try {
                const data = await getFollowedDog(CURRENT_USER_ID);
                setDogs(data);
            } catch (err) {
                console.error(err);
                setError(`Could not retrieve followed dogs.`);
            } finally {
                setLoading(false);
            }
        }
        loadDogs();
    }, []);

    async function handleUnfollow(dog) {
        try {
            await unfollowDog(CURRENT_USER_ID, dog.id);
            setDogs(dogs.filter((d) => d.id !== dog.id));
            setMessage(`No longer following ${dog.name}`);
        } catch (err) {
            console.error(err);
            setMessage(`Could not unfollow ${dog.name}.`);
        }
    }

    return (
        <section className="followed-page">
            <div className="tabs">
                <button className="tabs__tab tabs__tab--active">Hunde jeg følger</button>
                <button className="tabs__tab" disabled>Mine hunde</button>
            </div>

            {loading && <p>Henter hunde...</p>}
            {error && <p className="error">{error}</p>}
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