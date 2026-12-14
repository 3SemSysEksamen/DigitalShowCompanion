import { useEffect, useState } from 'react';
import { followDog, getFollowedDog, unfollowDog } from '../api/UserApi.js';

export function useFollowedDogs() {
    const [followedIds, setFollowedIds] = useState(new Set());
    const [error, setError] = useState(null);

    useEffect(() => {
        if (!sessionStorage.getItem('jwtToken')) return;
        let ignore = false;

        getFollowedDog()
            .then(dogs => { if (!ignore) setFollowedIds(new Set(dogs.map(d => d.id))); })
            .catch(err => console.error('Kunne ikke hente fulgte hunde:', err));

        return () => { ignore = true; };
    }, []);

    async function toggleFollow(dogId) {
        const wasFollowing = followedIds.has(dogId);
        setError(null);
        setFollowedIds(prev => toggleInSet(prev, dogId));

        try {
            if (wasFollowing) await unfollowDog(dogId);
            else await followDog(dogId);
        } catch (err) {
            console.error('Ændring i følge fejlede:', err);
            setFollowedIds(prev => toggleInSet(prev, dogId)); // rollback
            setError(err);
        }
    }

    return { followedIds, toggleFollow, error, clearError: () => setError(null) };
}

function toggleInSet(set, id) {
    const next = new Set(set);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    return next;
}