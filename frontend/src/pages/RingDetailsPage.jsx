import { useEffect, useState } from 'react';
import { getRingDetails } from '../api/RingApi';
import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import ErrorMessage from '../components/ErrorMessage.jsx';

export default function RingDetailsPage({ showDayId, ringId }) {
    const [ring, setRing] = useState(null);
    const [error, setError] = useState(null);

    useEffect(() => {
        let ignore = false; // ignorer svar hvis man når at skifte ring før svaret kommer

        setRing(null);
        setError(null);

        getRingDetails(showDayId, ringId)
            .then(data => { if (!ignore) setRing(data); })
            .catch(err => {
                console.error('Fejl ved hentning af ring:', err);
                if (!ignore) setError(err);
            });

        return () => { ignore = true; };
    }, [showDayId, ringId]);

    if (error) return <ErrorMessage title="Kunne ikke hente ringen" error={error} />;
    if (!ring) return <p>Henter ring...</p>;

    // TODO: Når backend understøtter det, skal ring.estimatesByEntryId hentes herfra.
    // Indtil da sender vi et tomt objekt, så TimeBadge falder tilbage til "planned".
    const estimatesByEntryId = ring.estimatesByEntryId || {};

    return (
        <section className="ring-page">
            <RingHeader ring={ring} />
            {ring.breedsInRing.map(breed => (
                <BreedSection
                    key={breed.breedName}
                    breed={breed}
                    ringStart={ring.plannedStart}
                    estimatesByEntryId={estimatesByEntryId}
                />
            ))}
        </section>
    );
}