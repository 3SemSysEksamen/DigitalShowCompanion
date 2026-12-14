import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { useEffect, useState } from 'react';
import { followDog, getFollowedDog, unfollowDog } from '../api/UserApi';
import { useDelayEstimates } from '../hooks/useDelayEstimates.js';
import { getRingDetails } from '../api/RingApi';
import { mapRingDetails } from '../features/ring/ringMapper';

export default function RingDetailsPage({ showDayId, ringId }) {
    const [ring, setRing] = useState(null);
    const [error, setError] = useState(null);
    const { estimatesByEntryId } = useDelayEstimates(ringId);
    const [followedIds, setFollowedIds] = useState(new Set());


    useEffect(() => {
        if (!showDayId) return;
        let ignore = false;
        setRing(null);
        setError(null);

        getRingDetails(showDayId, ringId)
            .then(data => {
                if (!ignore) {
                    // KØR MAPPINGEN HER
                    setRing(mapRingDetails(data));
                }
            })
            .catch(err => {
                console.error('Fejl ved hentning af ring:', err);
                if (!ignore) setError(err);
            });

        return () => { ignore = true; };
    }, [showDayId, ringId]);

    async function handleToggleFollow(dogId) {
        const wasFollowing = followedIds.has(dogId);
        setFollowedIds(prev => {
            const next = new Set(prev);
            if (wasFollowing) next.delete(dogId);
            else next.add(dogId);
            return next;
        });

        try {
            if (wasFollowing) await unfollowDog(dogId);
            else await followDog(dogId);
        } catch (err) {
            console.error('Ændring i følge fejlede:', err);
            // rollback
            setFollowedIds(prev => {
                const next = new Set(prev);
                if (wasFollowing) next.add(dogId);
                else next.delete(dogId);
                return next;
            });
        }
    }

    // GUARD: showDayId kommer fra URL'en (#/showday/7/ring/26), så den burde altid være sat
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
                    followedIds={followedIds}       // <-- NYT
                    onToggleFollow={handleToggleFollow} // <-- NYT
                />
            ))}
        </section>
    );
}
