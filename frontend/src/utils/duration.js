/** ISO-8601 duration ("PT15M", "PT1H30M", "PT-5M", "PT0S") → milliseconds, or null. */
export function parseIsoDuration(iso) {
    if (!iso || typeof iso !== 'string') return null;
    const m = /^PT(?:(-?\d+(?:\.\d+)?)H)?(?:(-?\d+(?:\.\d+)?)M)?(?:(-?\d+(?:\.\d+)?)S)?$/.exec(iso);
    if (!m) return null;
    const h   = Number(m[1]) || 0;
    const min = Number(m[2]) || 0;
    const s   = Number(m[3]) || 0;
    return Math.round((h * 3600 + min * 60 + s) * 1000);
}