import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import { useEffect, useState } from 'react';
import { getRingDetails } from '../api/RingApi';
import { useDelayEstimates } from '../hooks/useDelayEstimates.js';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { useEffect, useState } from 'react';
import { getRingDetails } from '../api/RingApi';
import { useDelayEstimates } from '../hooks/useDelayEstimates.js';

export default function RingDetailsPage({ showDayId, ringId }) {
    const [ring, setRing] = useState(null);
    const [error, setError] = useState(null);

    const { estimatesByEntryId } = useDelayEstimates(ringId);

    useEffect(() => {
        // GUARD: Hvis showDayId mangler, kan vi ikke hente data fra backend.
        if (!showDayId) return;
        let ignore = false;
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

    // GUARD: Vis en besked, hvis man refresher direkte på #/ring/12 uden showDayId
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
