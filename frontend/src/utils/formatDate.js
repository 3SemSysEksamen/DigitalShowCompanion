// Alle datoer fra backend kommer som "ÅÅÅÅ-MM-DD".
// "T12:00:00" lægger dem midt på dagen, så de ikke rykker en dag pga. tidszoner.
function toDate(isoDate) {
    return new Date(isoDate + "T12:00:00");
}

// "2027-02-13" -> "13.02.2027"
export function formatDate(isoDate) {
    return toDate(isoDate).toLocaleDateString("da-DK", {
        day: "2-digit", month: "2-digit", year: "numeric",
    });
}

// Én dato hvis start og slut er ens, ellers "13.02.2027 - 14.02.2027"
export function formatDateRange(startDate, endDate) {
    if (startDate === endDate) {
        return formatDate(startDate);
    }
    return `${formatDate(startDate)} - ${formatDate(endDate)}`;
}

// "2026-11-07" -> "Lørdag den 7. november 2026"
export function formatLongDate(isoDate) {
    const formatted = toDate(isoDate).toLocaleDateString("da-DK", {
        weekday: "long", day: "numeric", month: "long", year: "numeric",
    });
    return formatted.charAt(0).toUpperCase() + formatted.slice(1);
}

// Fuldt tidspunkt (dato + tid) -> "10:45"
export function formatTime(dateTime) {
    return new Date(dateTime).toLocaleTimeString("da-DK", {
        hour: "2-digit", minute: "2-digit",
    });
}

// "2026-11-07" -> "Lør 7.11."
export function formatShortDay(isoDate) {
    const formatted = toDate(isoDate).toLocaleDateString("da-DK", {
        weekday: "short", day: "numeric", month: "numeric",
    });
    return formatted.charAt(0).toUpperCase() + formatted.slice(1);
}