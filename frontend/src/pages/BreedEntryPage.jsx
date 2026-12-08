import { useEffect, useState } from 'react';
import { getEntriesFromBreed } from '../api/BreedEntryApi.js';
import { followDog, getFollowedDog, unfollowDog } from '../api/UserApi.js';
import { CURRENT_USER_ID } from '../utils/currentUser.js';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import { getBreedMeta, groupClassesBySex } from '../features/breed/breedEntryMapper';

// Siden er "container": henter data, ejer state og fordeler data + handlers ud til komponenterne.
export default function BreedEntryPage({ showDayId, breedId }) {
    const [breedEntry, setBreedEntry] = useState(null);
    const [followedIds, setFollowedIds] = useState(new Set()); // id'er på hunde brugeren følger
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // 1) Racens hunde
    useEffect(() => {
        async function fetchBreedEntry() {
            try {
                setLoading(true);
                setError(null);
                const data = await getEntriesFromBreed(showDayId, breedId);
                setBreedEntry(data);
            } catch (err) {
                console.error('Fejl ved hentning af race:', err);
                setError('Kunne ikke hente racen fra serveren.');
            } finally {
                setLoading(false);
            }
        }
        fetchBreedEntry();
    }, [showDayId, breedId]); // hent igen hvis man navigerer til en anden race

    // 2) Hvilke hunde brugeren følger. Fejler det, viser vi stadig racen - bare uden ★.
    useEffect(() => {
        async function fetchFollowed() {
            try {
                const dogs = await getFollowedDog(CURRENT_USER_ID);
                setFollowedIds(new Set(dogs.map(d => d.id)));
            } catch (err) {
                console.error('Kunne ikke hente fulgte hunde:', err);
            }
        }
        fetchFollowed();
    }, []);

    // Optimistisk opdatering: knappen skifter med det samme, rulles tilbage hvis serveren siger nej.
    async function handleToggleFollow(dogId) {
        const wasFollowing = followedIds.has(dogId);
        setFollowedIds(prev => toggleInSet(prev, dogId));

        try {
            if (wasFollowing) {
                await unfollowDog(CURRENT_USER_ID, dogId);
            } else {
                await followDog(CURRENT_USER_ID, dogId);
            }
        } catch (err) {
            console.error('Ændring i følg fejlede:', err);
            setFollowedIds(prev => toggleInSet(prev, dogId)); // rul tilbage
        }
    }

    if (loading) return <p>Henter race...</p>;
    if (error) return <p>{error}</p>;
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
        </>
    );
}

// React kræver et NYT Set-objekt for at opdage ændringen - derfor ingen .add()/.delete() på det gamle.
function toggleInSet(set, id) {
    const next = new Set(set);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    return next;
}
