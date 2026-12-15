import { describe, expect, it } from 'vitest';
import { getBreedWinners, getSexWinners } from './winners.js';

const dog = (id, fields = {}) => ({ id, classPlacement: null, sexPlacement: null, awards: [], ...fields });

describe('getSexWinners', () => {
    it('returns BIK 1-4 sorted by placement and skips baby and puppy classes', () => {
        const classes = [
            { dogClass: 'BABY', dogs: [dog(1, { sexPlacement: 1 })] },
            { dogClass: 'HVALP', dogs: [dog(2, { sexPlacement: 1 })] },
            { dogClass: 'AABEN', dogs: [dog(3, { sexPlacement: 2 }), dog(4)] },
            { dogClass: 'CHAMPION', dogs: [dog(5, { sexPlacement: 1 })] },
        ];

        expect(getSexWinners(classes).map(d => d.id)).toEqual([5, 3]);
    });

    it('returns an empty list before BIK is judged', () => {
        expect(getSexWinners([{ dogClass: 'AABEN', dogs: [dog(1, { classPlacement: 1 })] }])).toEqual([]);
    });
});

describe('getBreedWinners', () => {
    it('finds BIR, BIM and best baby in fixed order across sexes', () => {
        const classes = [
            { dogClass: 'BABY', dogs: [dog(1, { awards: ['BEST_BABY_IN_BREED'] })] },
            { dogClass: 'AABEN', dogs: [dog(2, { awards: ['CAC', 'BIM'] })] },
            { dogClass: 'CHAMPION', dogs: [dog(3, { awards: ['BIR'] })] },
        ];

        expect(getBreedWinners(classes).map(w => [w.type, w.dog.id]))
            .toEqual([['BIR', 3], ['BIM', 2], ['BEST_BABY_IN_BREED', 1]]);
    });

    it('returns an empty list when no breed awards are given yet', () => {
        expect(getBreedWinners([{ dogClass: 'AABEN', dogs: [dog(1, { awards: ['CAC'] })] }])).toEqual([]);
    });
});
