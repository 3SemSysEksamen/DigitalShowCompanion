import { useEffect, useState } from 'react';
import { getRingList, getRingDetails } from '../api/RingApi';

/**
 * Henter dommere for en race ved at finde den ring, racen skal bedømmes i.
 *
 * Brug: const judges = useJudgesForBreed(showDayId, breedEntry);
 */
export function useJudgesForBreed(showDayId, breedEntry) {
    const [judges, setJudges] = useState([]);

    useEffect(() => {
        if (!breedEntry || !showDayId) return;

        // 1. Find ringName fra den første hund med en ring.
        //    EntryBreedDTO: classesInBreed[].dogs[].dogShowingDTOList[] (samme sti som getBreedMeta)
        const showing = (breedEntry.classesInBreed ?? [])
            .flatMap(c => c.dogs ?? [])
            .flatMap(d => d.dogShowingDTOList ?? [])
            .find(s => s.ringName);

        if (!showing) return;

        const targetRingName = showing.ringName;
        let ignore = false;

        async function fetchJudges() {
            try {
                // 2. Slå ringen op i listen for at få ringId
                const ringList = await getRingList(showDayId);
                const ring = ringList.rings.find(r => r.ringName === targetRingName);

                if (!ring) return;

                // 3. Hent ring detaljer for at få dommerne
                const details = await getRingDetails(showDayId, ring.ringId);

                if (!ignore) {
                    setJudges(details.judgesInRing ?? []);
                }
            } catch (err) {
                // Fejler vi her, viser vi bare ingen dommere. Det må ikke blokere siden.
                console.error("Kunne ikke hente dommere for racen:", err);
            }
        }

        fetchJudges();

        return () => { ignore = true; };
    }, [showDayId, breedEntry]);

    return judges;
}