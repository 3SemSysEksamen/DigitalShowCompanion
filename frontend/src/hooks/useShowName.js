import { useEffect, useState } from 'react';
import { apiFetch } from '../api/ApiFetch.js';

export function useShowName(showDayId) {
    const [name, setName] = useState(null);

    useEffect(() => {
        if (!showDayId) { setName(null); return; }

        let cancelled = false;

        apiFetch(`/api/showday/${showDayId}`)
            .then((d) => {
                if (cancelled) return;
                // dækker både { name } og { show: { name } }
                setName(d?.name ?? d?.show?.name ?? null);
            })
            .catch(() => { if (!cancelled) setName(null); });

        return () => { cancelled = true; };
    }, [showDayId]);

    return name;
}