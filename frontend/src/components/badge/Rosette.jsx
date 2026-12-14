import { useId } from 'react';

/*
 * Rosette – plisseret roset i DKK-stil (som i "Bedømmelsesforløbet"-folderen).
 *
 * Opbygning (tegnet bagfra og frem, ligesom lag i Photoshop):
 *   1. To korte bånd med V-snit, der stikker ud under rosetten
 *   2. Den plisserede skive: en "stjerne" med mange spidser + radiale streger (folderne)
 *   3. En guldring
 *   4. Hvid midte med tekst (BIR, BIM, 1-4) – eller en lille plisseret knap uden tekst
 *
 * Alle farver ligger i ROSETTES herunder, så nye rosetter (fx BIS, veteran) blot er en ny linje.
 */

// Farverne er samplet "ved øjemål" fra DKK's PDF.
export const ROSETTES = {
    BIR: {
        label: 'Bedst i Racen (BIR)',
        text: 'BIR',
        pleat: '#8e1b1b', pleatDark: '#4f0b0b',
        ribbons: ['#b3262a', '#f2c230'],
    },
    BIM: {
        label: 'Bedst i Modsat Køn (BIM)',
        text: 'BIM',
        pleat: '#2f7d32', pleatDark: '#174a1a',
        ribbons: ['#3c9a40', '#e6e6df'],
    },
    BEST_BABY_IN_BREED: {
        label: 'Bedste Baby i Racen',
        text: null,
        pleat: '#8c1f24', pleatDark: '#4d0d10',
        ribbons: ['#a3282c', '#a3282c'],
    },
    BEST_PUPPY_IN_BREED: {
        label: 'Bedste Hvalp i Racen',
        text: null,
        pleat: '#e48aa3', pleatDark: '#b9566f',
        ribbons: ['#e693aa', '#e693aa'],
    },
    // Bedst i Gruppen. Findes ikke i AwardType endnu (udskudt), men komponenten er klar.
    BIG_1: { label: 'Bedst i Gruppen, 1. plads', text: '1', pleat: '#c8202a', pleatDark: '#7a0f15', ribbons: ['#d8323a', '#d8323a'] },
    BIG_2: { label: 'Bedst i Gruppen, 2. plads', text: '2', pleat: '#2441a8', pleatDark: '#11205e', ribbons: ['#2f50c0', '#2f50c0'] },
    BIG_3: { label: 'Bedst i Gruppen, 3. plads', text: '3', pleat: '#ecd024', pleatDark: '#a88f0c', ribbons: ['#f2da3a', '#f2da3a'] },
    BIG_4: { label: 'Bedst i Gruppen, 4. plads', text: '4', pleat: '#2f8f3a', pleatDark: '#14521b', ribbons: ['#38a344', '#38a344'] },
};

/** Er denne award-type en, vi tegner som roset? Bruges i DogRow til at vælge roset vs. tekst-badge. */
export const isRosette = (type) => Boolean(type && ROSETTES[String(type).toUpperCase()]);

// ---------- Geometri (beregnes én gang, når modulet indlæses) ----------
const CX = 24;          // centrum x
const CY = 21;          // centrum y (lidt over midten, så båndene har plads)
const PLEATS = 30;      // antal folder
const R_OUT = 19;       // yderste spids
const R_IN = 17.2;      // "dal" mellem to spidser

const polar = (r, angle) => [
    +(CX + r * Math.cos(angle)).toFixed(2),
    +(CY + r * Math.sin(angle)).toFixed(2),
];

// Stjerne med 2*PLEATS punkter: skiftevis ude og inde -> takket/plisseret kant
const PLEAT_OUTLINE = Array.from({ length: PLEATS * 2 }, (_, i) => {
    const angle = (i / (PLEATS * 2)) * Math.PI * 2;
    return polar(i % 2 === 0 ? R_OUT : R_IN, angle).join(',');
}).join(' ');

// Fold-streger fra guldringen ud til hver "dal"
const PLEAT_LINES = Array.from({ length: PLEATS }, (_, i) => {
    const angle = ((i * 2 + 1) / (PLEATS * 2)) * Math.PI * 2;
    const [x1, y1] = polar(11.5, angle);
    const [x2, y2] = polar(R_IN, angle);
    return `M${x1} ${y1}L${x2} ${y2}`;
}).join('');

// Lille plisseret knap i midten (baby/hvalp har ingen tekst i PDF'en)
const BUTTON_LINES = Array.from({ length: 16 }, (_, i) => {
    const angle = (i / 16) * Math.PI * 2;
    const [x1, y1] = polar(2.5, angle);
    const [x2, y2] = polar(8.5, angle);
    return `M${x1} ${y1}L${x2} ${y2}`;
}).join('');

// Et bånd: rektangel-agtig strimmel med V-snit i bunden. Roteres ud til hver side.
const RIBBON = 'M-5 0 L5 0 L5 22 L0 17.5 L-5 22 Z';

export default function Rosette({ type, size = 32, title }) {
    const key = String(type ?? '').toUpperCase();
    const r = ROSETTES[key];
    // useId giver et unikt id pr. instans, så gradienter ikke "låner" farver fra en anden roset på siden.
    // React-id'er kan indeholde tegn som ':' eller '«', som ikke virker i url(#...), så de fjernes.
    const uid = useId().replace(/[^a-zA-Z0-9_-]/g, '');
    if (!r) return null;

    const label = title ?? r.label;
    const shade = `rosette-shade-${uid}`;
    const gold = `rosette-gold-${uid}`;
    const fontSize = r.text && r.text.length > 1 ? 8.6 : 12;

    return (
        <svg
            className="rosette"
            viewBox="0 0 48 52"
            width={size}
            height={(size * 52) / 48}
            role="img"
            aria-label={label}
        >
            <title>{label}</title>
            <defs>
                {/* Lys fra øverst til venstre giver lidt dybde, ligesom i PDF'en */}
                <radialGradient id={shade} cx="40%" cy="35%" r="70%">
                    <stop offset="0%" stopColor="#fff" stopOpacity="0.25" />
                    <stop offset="60%" stopColor="#fff" stopOpacity="0" />
                    <stop offset="100%" stopColor="#000" stopOpacity="0.25" />
                </radialGradient>
                <linearGradient id={gold} x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0%" stopColor="#f6dc8a" />
                    <stop offset="50%" stopColor="#b8862b" />
                    <stop offset="100%" stopColor="#f0cf6e" />
                </linearGradient>
            </defs>

            {/* 1. Bånd (bag skiven) */}
            <path d={RIBBON} fill={r.ribbons[0]} transform={`translate(${CX - 6} 28) rotate(22)`} />
            <path d={RIBBON} fill={r.ribbons[1]} transform={`translate(${CX + 6} 28) rotate(-22)`} />
            <path d={RIBBON} fill="#000" opacity="0.08" transform={`translate(${CX + 6} 28) rotate(-22)`} />

            {/* 2. Plisseret skive */}
            <polygon points={PLEAT_OUTLINE} fill={r.pleat} />
            <path d={PLEAT_LINES} stroke={r.pleatDark} strokeWidth="0.9" opacity="0.8" />
            <polygon points={PLEAT_OUTLINE} fill={`url(#${shade})`} />

            {r.text ? (
                <>
                    {/* 3. Guldring + 4. hvid midte med tekst */}
                    <circle cx={CX} cy={CY} r="11.5" fill={`url(#${gold})`} />
                    <circle cx={CX} cy={CY} r="10" fill="#fff" />
                    <text
                        x={CX}
                        y={CY}
                        textAnchor="middle"
                        dominantBaseline="central"
                        fontFamily="Arial Narrow, Arial, Helvetica, sans-serif"
                        fontWeight="800"
                        fontSize={fontSize}
                        fill="#161616"
                    >
                        {r.text}
                    </text>
                </>
            ) : (
                <>
                    {/* Baby/hvalp: lille plisseret knap i stedet for tekst */}
                    <circle cx={CX} cy={CY} r="10" fill={r.pleatDark} opacity="0.35" />
                    <circle cx={CX} cy={CY} r="8.5" fill={r.pleat} />
                    <path d={BUTTON_LINES} stroke={r.pleatDark} strokeWidth="0.7" opacity="0.7" />
                    <circle cx={CX} cy={CY} r="2.8" fill={r.pleatDark} opacity="0.6" />
                </>
            )}
        </svg>
    );
}
