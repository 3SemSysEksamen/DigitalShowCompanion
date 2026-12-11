import { useEffect, useState } from 'react';
import { apiFetch } from '../api/ApiFetch.js';

export function useShowName(showDayId) {
    const [name, setName] = useState(null);
    useEffect(() => {
        if (!showDayId) { setName(null); return; }
        let cancelled = false;
        apiFetch(`/api/showday/${showDayId}`)
            .then(d => { if (!cancelled) setName(d.showName); })
            .catch(() => { if (!cancelled) setName(null); });
        return () => { cancelled = true; };
    }, [showDayId]);
    return name;
}