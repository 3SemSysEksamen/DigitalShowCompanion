import { parseIsoDuration } from './duration.js';

export const formatClock = (time) => time?.slice(0, 5) ?? null;

// Udstillingerne foregår i Danmark, så tidsstempler vises altid i dansk tid,
// uanset hvilken tidszone browseren står i (#162).
export const APP_TIME_ZONE = 'Europe/Copenhagen';

const clockFormat = new Intl.DateTimeFormat('da-DK', {
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23',
    timeZone: APP_TIME_ZONE,
});

// Tidsstempel fra backend (Instant, ISO-8601 i UTC, fx "2026-12-05T09:17:00Z") -> "10:17" i dansk tid.
// Backend sender altid "Z"; en streng uden zone ville blive læst som browserens lokale tid.
// da-DK skriver "10.17", så delene samles med kolon som resten af appen (formatClock).
export const formatJudgedTime = (isoInstant) => {
    if (!isoInstant) return null;
    const date = new Date(isoInstant);
    if (Number.isNaN(date.getTime())) return null;
    const parts = Object.fromEntries(clockFormat.formatToParts(date).map(p => [p.type, p.value]));
    return `${parts.hour}:${parts.minute}`;
};

// Tidsstempel (UTC) -> dansk kalenderdato "ÅÅÅÅ-MM-DD" (ikke UTC-datoen, der kan være dagen før)
export const judgedDate = (isoInstant) => {
    if (!isoInstant) return null;
    const date = new Date(isoInstant);
    if (Number.isNaN(date.getTime())) return null;
    // sv-SE giver formatet ÅÅÅÅ-MM-DD
    return date.toLocaleDateString('sv-SE', { timeZone: APP_TIME_ZONE });
};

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

// EntryEstimate fra /api/delays/{ringId}/entries -> forventet klokkeslæt "HH:MM", eller null.
// estimatedStart er et offset fra ringens planlagte start (RingDetailsDTO.plannedStart /
// DogShowingDTO.ringStart), så ring- og raceside skal begge lægge det til netop den tid.
export const estimatedClock = (ringStart, estimate) => {
    if (!estimate?.estimatedStart) return null;
    return formatClockWithDuration(ringStart, parseIsoDuration(estimate.estimatedStart));
};
