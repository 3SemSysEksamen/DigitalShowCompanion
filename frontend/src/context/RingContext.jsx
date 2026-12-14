import { createContext, useContext, useMemo } from 'react';

// Defaults gør, at komponenter også virker uden provider (fx i StyleGuide).
const RingContext = createContext({
    getEstimate: () => null,
    followedIds: new Set(),
    onToggleFollow: null,
});

// Virker med både Map (useDelayEstimates) og almindeligt objekt (mocks)
function lookup(estimatesByEntryId, id) {
    if (id == null || !estimatesByEntryId) return null;
    if (typeof estimatesByEntryId.get === 'function') {
        return estimatesByEntryId.get(id) ?? null;
    }
    return estimatesByEntryId[id] ?? null;
}

export function RingProvider({ estimatesByEntryId, followedIds, onToggleFollow, children }) {
    const value = useMemo(() => ({
        getEstimate: (entryId) => lookup(estimatesByEntryId, entryId),
        followedIds,
        onToggleFollow,
    }), [estimatesByEntryId, followedIds, onToggleFollow]);

    return <RingContext value={value}>{children}</RingContext>;
}

export const useRingContext = () => useContext(RingContext);