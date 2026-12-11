import { useEffect, useState } from 'react';
import { apiFetch } from '../api/ApiFetch.js';

import DogPage from '../features/dog/DogPage.jsx';

export default function DogDetailsPage({ showdayId, dogId }) {
    const [dog, setDog] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        // Vælg endpoint baseret på om vi har en showdayId
        const url = showdayId
            ? `/api/showday/${showdayId}/dog/${dogId}`
            : `/api/dog/${dogId}`; // Det nye endpoint backend skal lave i morgen

        apiFetch(url)
            .then(res => {
                if (!res.ok) throw new Error("Kunne ikke hente hund");
                return res.json();
            })
            .then(data => {
                setDog(data);
                setLoading(false);
            })
            .catch(err => {
                setError(err);
                setLoading(false);
            });
    }, [showdayId, dogId]);

    if (loading) return <p>Henter hund...</p>;
    if (error) return <p className="error">Fejl: {error.message}</p>;
    if (!dog) return null;

    const mode = showdayId ? 'show' : 'history';
    return <DogPage dog={dog} viewMode={mode} />;
}