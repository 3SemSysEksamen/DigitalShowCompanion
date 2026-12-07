import {useEffect, useState} from "react";
import {getFollowedDog} from "../api/UserApi.js";

//TODO: midlertidigt, til login er lavet.
const CURRENT_USER_ID = 2898;

export default function FollowedDogPage() {
    const [dogs, setDogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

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
    },[]);

    return (
        <section className="followed-page">
            <div className="tabs">
                <button className="tabs__tab tabs__tab--active">Hunde jeg følger</button>
                <button className="tabs__tab" disabled>Mine hunde</button>
            </div>

            {loading && <p>Henter hunde...</p>}
            {error && <p className="error">{error}</p>}
            {!loading && !error && dogs.length === 0 && <p>Du følger ingen hunde endnu.</p>}

            <ul>
                {dogs.map((dog) => (
                    <li key={dog.id}>{dog.name} – {dog.breed}</li>
                ))}
            </ul>
        </section>
    );
}