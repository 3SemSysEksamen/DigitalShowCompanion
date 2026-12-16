import { formatClock } from './time.js';

// Køteksten for én hund på "Min side" → "I dag", fx "12 hunde foran · ca. 35 min (kl. 10:35)".
// Tallene kommer færdigregnede fra backenden (GET /api/user/me/today); her formateres de kun.
export function queueText(today) {
    if (today.dogsAhead == null) return 'Intet tidsestimat for ringen endnu';
    if (today.dogsAhead === 0) return 'Din hund bedømmes nu';

    const dogs = today.dogsAhead === 1 ? '1 hund foran' : `${today.dogsAhead} hunde foran`;
    const clock = formatClock(today.estimatedStart);
    return `${dogs} · ca. ${formatWait(today.waitMinutes)}${clock ? ` (kl. ${clock})` : ''}`;
}

function formatWait(minutes) {
    if (minutes < 60) return `${minutes} min`;
    const hours = Math.floor(minutes / 60);
    const rest = minutes % 60;
    return rest === 0 ? `${hours} t` : `${hours} t ${rest} min`;
}
