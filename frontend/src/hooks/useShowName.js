import { useState, useEffect } from 'react';
import { apiFetch} from "../api/ApiFetch.js";

export function useShowName(showDayId) {
    const [name, setName] = useState(null);

    useEffect(() => {
        if (!showDayId) { setName(null); return; }

        let cancelled = false;

        apiFetch(`/api/show/${showDayId}`)
            .then((d) => {
                if (cancelled) return;
                setName(d?.name ?? null);
            })
            .catch(() => { if (!cancelled) setName(null); });

        return () => { cancelled = true; };
    }, [showDayId]);

    return name;
}