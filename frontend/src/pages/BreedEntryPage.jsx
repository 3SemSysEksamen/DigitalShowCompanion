import { useEffect, useState } from 'react';
import { getEntriesFromBreed } from '../api/BreedEntryApi.js';
import { followDog, getFollowedDog, unfollowDog } from '../api/UserApi.js';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import BreedWinnersAccordion from '../features/results/BreedWinnersAccordion';
import { getBreedMeta, groupClassesBySex } from '../features/breed/breedEntryMapper';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { useJudgesForBreed } from '../hooks/useJudgesForBreed.js'; // <-- NYT HOOK

export default function BreedEntryPage({ showDayId, breedId }) {
    const [breedEntry, setBreedEntry] = useState(null);
    const [followedIds, setFollowedIds] = useState(new Set());
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    // Fejl ved følg/stop med at følge. Holdes adskilt fra `error`, så en fejlet
    // handling ikke skjuler hele siden, men vises som en besked over hundene.
    const [actionError, setActionError] = useState(null);

    // NYT: Henter dommere asynkront via vores nye hook
    const judges = useJudgesForBreed(showDayId, breedEntry);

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

    useEffect(() => {
        let ignore = false;

        async function fetchFollowed() {
            try {
                const dogs = await getFollowedDog();
                if (!ignore) setFollowedIds(new Set(dogs.map(d => d.id)));
            } catch (err) {
                console.error('Kunne ikke hente fulgte hunde:', err);
            }
        }
        fetchFollowed();

        return () => { ignore = true; };
    }, []);

    async function handleToggleFollow(dogId) {
        const wasFollowing = followedIds.has(dogId);
        setActionError(null);
        setFollowedIds(prev => toggleInSet(prev, dogId));

        try {
            if (wasFollowing) {
                await unfollowDog(dogId);
            } else {
                await followDog(dogId);
            }
        } catch (err) {
            console.error('Ændring i følge fejlede:', err);
            setFollowedIds(prev => toggleInSet(prev, dogId)); // rul den optimistiske ændring tilbage
            setActionError(err);
        }
    }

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
                judges={judges} // <-- Sendes fra hook
                aboutUrl={breedEntry.link} // <-- Fra BreedDTO (backend)
                description={breedEntry.description} // <-- Fra BreedDTO (backend)
            />

            <ErrorMessage
                title="Kunne ikke ændre, hvilke hunde du følger"
                error={actionError}
                onDismiss={() => setActionError(null)}
            />

            {sexGroups.map(group => (
                <SexSection
                    key={group.sex}
                    sex={group.sex}
                    classes={group.classes}
                    followedIds={followedIds}
                    onToggleFollow={handleToggleFollow}
                />
            ))}

            <BreedWinnersAccordion
                classes={sexGroups.flatMap(group => group.classes)}
                followedIds={followedIds}
                onToggleFollow={handleToggleFollow}
            />
        </>
    );
}

function toggleInSet(set, id) {
    const next = new Set(set);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    return next;
}