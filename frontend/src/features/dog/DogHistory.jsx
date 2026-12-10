import { useMemo } from 'react';
import Accordion from '../../components/Accordion.jsx';
import DogHistoryRow from './DogHistoryRow.jsx';

/**
 * Viser hundens samlede historik.
 * Grupperer bedømmelser efter show og viser dem i accordions.
 *
 * FORUDSÆTTER: At JudgingDTO indeholder `showName`, `showDate` og `judgeName`.
 * (Ellers vil grupperingen fejle og vise "Ukendt show").
 */
export default function DogHistory({ judgings = [] }) {
    import {useMemo} from 'react';
    import Accordion from '../../components/Accordion.jsx';
    import DogHistoryRow from './DogHistoryRow.jsx';

    export default function DogHistory({judgings = []}) {

        // 1. Filtrer nulls fra backend væk
        const validJudgings = judgings.filter(Boolean);

        //  useMemo herop nu, FØR nogen form for early return
        // 2. Grupper efter show. Vi bruger showDayId (eller et fallback unikt ID)
        // Vi bruger useMemo for at undgå at genberegne på hvert render.
        const groupedByShow = useMemo(() => {
            const groups = new Map();

            validJudgings.forEach(j => {
                // Fallback til dato hvis showDayId mangler
                const key = j.showDayId ?? j.showDate ?? j.judgedAt;
                if (!groups.has(key)) {
                    groups.set(key, {
                        showName: j.showName ?? 'Ukendt udstilling',
                        showDate: j.showDate ?? j.judgedAt?.split('T')[0],
                        items: []
                    });
                }
                groups.get(key).items.push(j);
            });
            // Sortér så nyeste shows er øverst
            return Array.from(groups.values()).sort((a, b) => {
                return new Date(b.showDate) - new Date(a.showDate);
            });
        }, [validJudgings]);

        // Returnerer tidligt
        if (validJudgings.length === 0) {
            return <p className="text-muted">Ingen historik endnu.</p>;
        }

        return (
            <div className="dog-history">
                <h3>Resultathistorik</h3>
                {groupedByShow.map((group, index) => (
                    <Accordion
                        key={group.showDate}
                        title={group.showName}
                        trailing={group.showDate}
                        defaultOpen={index === 0} // Åben den nyeste automatisk
                    >
                        <ul className="dog-history__list">
                            {group.items.map((judging, i) => (
                                <DogHistoryRow key={i} judging={judging}/>
                            ))}
                        </ul>
                    </Accordion>
                ))}
            </div>
        );
    }
}