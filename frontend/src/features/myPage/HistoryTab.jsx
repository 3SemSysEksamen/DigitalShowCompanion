import { useEffect, useState } from "react";
import { getHistory } from "../../api/UserApi.js";
import ErrorMessage from "../../components/ErrorMessage.jsx";
import DogHistory from "../dog/DogHistory.jsx";

// "Min side" → "Historik": tidligere bedømmelser for de fulgte hunde (#165).
// Selve visningen genbruger DogHistory fra hundeprofilen.
export default function HistoryTab() {
    const [dogs, setDogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        let ignore = false;
        getHistory()
            .then((data) => { if (!ignore) setDogs(data); })
            .catch((err) => {
                console.error(err);
                if (!ignore) setError(err);
            })
            .finally(() => { if (!ignore) setLoading(false); });
        return () => { ignore = true; };
    }, []);

    if (loading) return <p>Henter historik...</p>;
    if (error) return <ErrorMessage title="Kunne ikke hente historikken" error={error} />;
    if (dogs.length === 0) return <p>Du følger ingen hunde endnu.</p>;

    return (
        <div className="my-history">
            {dogs.map((dog) => (
                <section key={dog.dogId} className="my-history__dog">
                    <h2 className="my-history__name">
                        {dog.dogName} <span className="text-muted">{dog.breed}</span>
                    </h2>
                    <DogHistory judgings={dog.judgings} />
                </section>
            ))}
        </div>
    );
}
