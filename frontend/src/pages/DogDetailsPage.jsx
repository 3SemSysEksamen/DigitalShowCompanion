import { useEffect, useState } from 'react';
import { dog as getDog } from '../api/DogApi.js';
import ErrorMessage from '../components/ErrorMessage.jsx';

import DogPage from '../features/dog/DogPage.jsx';

export default function DogDetailsPage({ showdayId, dogId }) {
    const [dog, setDog] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        // Global hundeprofil (#/dog/:id) har endnu intet endpoint i backenden
        if (!showdayId) return;
        let ignore = false;

        // apiFetch returnerer allerede JSON og kaster ApiError ved fejl,
        // så der skal ikke tjekkes res.ok eller kaldes res.json() her.
        getDog(showdayId, dogId)
            .then(data => { if (!ignore) setDog(data); })
            .catch(err => {
                console.error('Fejl ved hentning af hund:', err);
                if (!ignore) setError(err);
            })
            .finally(() => { if (!ignore) setLoading(false); });

        return () => { ignore = true; };
    }, [showdayId, dogId]);

    if (!showdayId) {
        return <p>Hundens profil på tværs af udstillinger er ikke lavet endnu.</p>;
    }
    if (loading) return <p>Henter hund...</p>;
    if (error) return <ErrorMessage title="Kunne ikke hente hunden" error={error} />;
    if (!dog) return null;

    return <DogPage dog={dog} viewMode="show" />;
}