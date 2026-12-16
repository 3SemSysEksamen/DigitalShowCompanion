// Ruterne bruger kun numeriske id'er (fx /showday/7/ring/26).
// React Router matcher alt i et segment, så vi tjekker selv, at id'erne er tal.
// Returnerer null, hvis et id ikke er et tal — så viser App "Siden findes ikke" som før.
export function parseNumericParams(params) {
    const parsed = {};
    for (const [name, value] of Object.entries(params)) {
        if (!/^\d+$/.test(value ?? '')) return null;
        parsed[name] = Number(value);
    }
    return parsed;
}

// Id'et på den udstillingsdag, URL'en peger på (fx 7 i /showday/7/rings), ellers null.
export function showDayIdFromPath(pathname) {
    const match = pathname.match(/^\/showday\/(\d+)(\/|$)/);
    return match ? Number(match[1]) : null;
}
