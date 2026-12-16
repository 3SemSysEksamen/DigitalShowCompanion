import DogRow from '../../components/DogRow.jsx';
import { useRingContext } from '../../context/RingContext.jsx';
import { estimatedClock } from '../../utils/time.js';

// DogRow med tidsestimat og følg-knap fra RingContext. Bruges af både ringsiden og
// racesiden, så samme hund vises ens begge steder (review på #177).
// ringStart er ringens planlagte start ("HH:MM:SS"), som estimatets offset regnes fra.
export default function EstimatedDogRow({ dog, ringStart }) {
    const { getEstimate, followedIds, onToggleFollow } = useRingContext();

    const estimate = getEstimate(dog.entryId);
    const estimatedEntrance = estimatedClock(ringStart, estimate);

    return (
        <DogRow
            dog={dog}
            estimate={estimatedEntrance ? { ...estimate, estimatedEntrance } : null}
            isFollowing={followedIds.has(dog.id)}
            onToggleFollow={onToggleFollow}
        />
    );
}
