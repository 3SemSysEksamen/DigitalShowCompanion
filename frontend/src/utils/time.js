export const formatClock = (time) => time?.slice(0, 5) ?? null;

export const formatJudgedTime = (isoDateTime) =>
    new Date(isoDateTime).toLocaleTimeString('da-DK', { hour: '2-digit', minute: '2-digit' });

export const formatClockWithDuration = (ringStart, duration) => {
    // RETTET: Brug == null i stedet for !duration, så vi ikke fejler på 0.
    if (!ringStart || duration == null) return null;

    const [hours, minutes] = ringStart.split(':').map(Number);
    const startTime = new Date();
    startTime.setHours(hours, minutes, 0, 0);

    const estimatedTime = new Date(startTime.getTime() + duration);

    // Tvinger formatet HH:MM uanset browser-locale
    const hh = String(estimatedTime.getHours()).padStart(2, '0');
    const mm = String(estimatedTime.getMinutes()).padStart(2, '0');

    return `${hh}:${mm}`;
};