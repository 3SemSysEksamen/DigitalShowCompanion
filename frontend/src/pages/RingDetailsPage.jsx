import { useEffect, useState } from 'react';
import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { RingProvider } from '../context/RingContext.jsx';
import { useDelayEstimates } from '../hooks/useDelayEstimates.js';
import { useFollowedDogs } from '../hooks/useFollowedDogs.js';
import { getRingDetails } from '../api/RingApi';
import { mapRingDetails } from '../features/ring/ringMapper';

export default function RingDetailsPage({ showDayId, ringId }) {
    const [ring, setRing] = useState(null);
    const [error, setError] = useState(null);

    const { estimatesByEntryId } = useDelayEstimates(ringId);
    const { followedIds, toggleFollow, error: followError, clearError } = useFollowedDogs();

    useEffect(() => {
        if (!showDayId) return;
        let ignore = false;
        setRing(null);
        setError(null);

        getRingDetails(showDayId, ringId)
            .then(data => { if (!ignore) setRing(mapRingDetails(data)); })
            .catch(err => {
                console.error('Fejl ved hentning af ring:', err);
                if (!ignore) setError(err);
            });

        return () => { ignore = true; };
    }, [showDayId, ringId]);

    if (!showDayId) {
        return (
            <p className="error">
                Kan ikke hente ringen, fordi udstillingsdagen mangler.
                Gå venligst via ringoversigten for at vælge en dag.
            </p>
        );
    }

    if (error) return <ErrorMessage title="Kunne ikke hente ringen" error={error} />;
    if (!ring) return <p>Henter ring...</p>;

    return (
        <section className="ring-page">
            <RingHeader ring={ring} />

            <ErrorMessage
                title="Kunne ikke ændre, hvilke hunde du følger"
                error={followError}
                onDismiss={clearError}
            />

            <RingProvider
                estimatesByEntryId={estimatesByEntryId}
                followedIds={followedIds}
                onToggleFollow={toggleFollow}
            >
                {ring.breedsInRing.map(breed => (
                    <BreedSection
                        key={breed.breedName}
                        breed={breed}
                        ringStart={ring.plannedStart}
                    />
                ))}
            </RingProvider>
        </section>
    );
}