import { useEffect, useState } from 'react';
import { getEntriesFromBreed } from '../api/BreedEntryApi.js';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import { getBreedMeta, groupClassesBySex } from '../features/breed/breedEntryMapper';

// Siden er "container": henter data, håndterer loading/fejl og fordeler data ud til komponenterne.
export default function BreedEntryPage({ showDayId, breedId }) {
    const [breedEntry, setBreedEntry] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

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
                judges={[]}     // TODO: findes ikke i EntryBreedDTO endnu
                aboutUrl={null} // TODO: link til koebhund.dk
            />

            {sexGroups.map(group => (
                <SexSection key={group.sex} sex={group.sex} classes={group.classes} />
            ))}
        </>
    );
}
