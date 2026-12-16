import { useEffect, useState } from 'react';
import { getEntriesFromBreed } from '../api/BreedEntryApi.js';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import { getBreedMeta, getBreedRingIds, groupClassesBySex } from '../features/breed/breedEntryMapper';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { RingProvider } from '../context/RingContext.jsx';
import { useJudgesForBreed } from '../hooks/useJudgesForBreed.js';
import { useDelayEstimates } from '../hooks/useDelayEstimates.js';
import { useFollowedDogs } from '../hooks/useFollowedDogs.js';

export default function BreedEntryPage({ showDayId, breedId }) {
    const [breedEntry, setBreedEntry] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // Henter dommere asynkront via ringen, racen bedømmes i
    const judges = useJudgesForBreed(showDayId, breedEntry);

    // Samme tidsestimater og følg-logik som ringsiden, så rækkerne viser det samme (review på #177)
    const { estimatesByEntryId } = useDelayEstimates(getBreedRingIds(breedEntry?.classesInBreed));
    const { followedIds, toggleFollow, error: followError, clearError } = useFollowedDogs();

    useEffect(() => {
        async function fetchBreedEntry() {
            try {
                setLoading(true);
                setError(null);
                const data = await getEntriesFromBreed(showDayId, breedId);
                setBreedEntry(data);
            } catch (err) {
                console.error('Fejl ved hentning af race:', err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        fetchBreedEntry();
    }, [showDayId, breedId]);

    if (loading) return <p>Henter race...</p>;
    if (error) return <ErrorMessage title="Kunne ikke hente racen" error={error} />;
    if (!breedEntry) return null;

    const { ringName, plannedStart } = getBreedMeta(breedEntry.classesInBreed);
    const sexGroups = groupClassesBySex(breedEntry.classesInBreed);

    return (
        <>
            <BreedHeader
                name={breedEntry.name}
                imageUrl={breedEntry.imageUrl}
                ringName={ringName}
                plannedStart={plannedStart}
                judges={judges}
                aboutUrl={breedEntry.link}
                description={breedEntry.description}
            />

            {/* Fejl ved følg/stop med at følge vises over hundene i stedet for at skjule siden */}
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
                {sexGroups.map(group => (
                    <SexSection key={group.sex} sex={group.sex} classes={group.classes} />
                ))}
            </RingProvider>
        </>
    );
}
