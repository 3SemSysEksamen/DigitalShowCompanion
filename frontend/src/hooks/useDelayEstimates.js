import { useEffect, useState } from 'react';
import { getRingDelay, getEntryEstimates } from '../api/DelayApi.js';

/**
 * Henter forsinkelses-data for én ring.
 *
 * Returnerer:
 *   ringDelay        — ISO-duration ("PT15M") eller null
 *   estimatesByEntryId — Map<entryId, EntryEstimate>
 *   loading / error
 */

export function useDelayEstimates(ringId) {
    const [ringDelay, setRingDelay] = useState(null);
    const [estimates, setEstimates] = useState(new Map());
    const [loading, setLoading]     = useState(false);
    const [error, setError]         = useState(null);

    useEffect(() => {
        if (!ringId) {
            setRingDelay(null);
            setEstimates(new Map());
            return;
        }
        let cancelled = false;
        setLoading(true);
        setError(null);

        Promise.all([
            getRingDelay(ringId).catch(() => null),
            getEntryEstimates(ringId).catch(() => []),
        ])
            .then(([delay, entries]) => {
                if (cancelled) return;
                setRingDelay(delay);
                const map = new Map();
                for (const e of entries ?? []) map.set(e.entryId, e);
                setEstimates(map);
            })
            .catch(err => { if (!cancelled) setError(err); })
            .finally(() => { if (!cancelled) setLoading(false); });

        return () => { cancelled = true; };
    }, [ringId]);

    return { ringDelay, estimatesByEntryId: estimates, loading, error };
}