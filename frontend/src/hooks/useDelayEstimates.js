import { useEffect, useState } from 'react';
import { getRingDelay, getEntryEstimates } from '../api/DelayApi.js';

/**
 * Henter forsinkelses-data for én ring (ringsiden) eller flere ringe (racesiden,
 * hvor en race kan være delt over flere ringe).
 *
 * Returnerer:
 *   ringDelay        — ISO-duration ("PT15M") eller null; kun ved præcis én ring
 *   estimatesByEntryId — Map<entryId, EntryEstimate> på tværs af ringene
 *   loading / error
 */

export function useDelayEstimates(ringIdOrIds) {
    const [ringDelay, setRingDelay] = useState(null);
    const [estimates, setEstimates] = useState(new Map());
    const [loading, setLoading]     = useState(false);
    const [error, setError]         = useState(null);

    // Stabil nøgle, så et nyt array med samme ringe ikke henter igen
    const ringIds = [].concat(ringIdOrIds ?? []).filter(Boolean);
    const ringKey = ringIds.join(',');

    useEffect(() => {
        const ids = ringKey ? ringKey.split(',').map(Number) : [];
        if (ids.length === 0) {
            setRingDelay(null);
            setEstimates(new Map());
            return;
        }
        let cancelled = false;
        setLoading(true);
        setError(null);

        Promise.all([
            ids.length === 1 ? getRingDelay(ids[0]).catch(() => null) : null,
            ...ids.map(id => getEntryEstimates(id).catch(() => [])),
        ])
            .then(([delay, ...entriesPerRing]) => {
                if (cancelled) return;
                setRingDelay(delay);
                const map = new Map();
                for (const e of entriesPerRing.flat()) map.set(e.entryId, e);
                setEstimates(map);
            })
            .catch(err => { if (!cancelled) setError(err); })
            .finally(() => { if (!cancelled) setLoading(false); });

        return () => { cancelled = true; };
    }, [ringKey]);

    return { ringDelay, estimatesByEntryId: estimates, loading, error };
}
