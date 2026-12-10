export const formatClock = (time) => time?.slice(0, 5) ?? null; // "12:00:00" → "12:00"

export const formatJudgedTime = (isoDateTime) =>
    new Date(isoDateTime).toLocaleTimeString('da-DK', { hour: '2-digit', minute: '2-digit' });