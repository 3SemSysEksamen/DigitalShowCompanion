import { describe, expect, it } from 'vitest';
import { DOG_ROW_CONTEXT, getDogRowMarkers } from './dogRowMarkers.js';

const dog = {
    grade: 'EXCELLENT', hasCk: true, classPlacement: 1, sexPlacement: 2,
    awards: ['CK', 'CACIB', 'CAC', 'BIR'],
};

describe('getDogRowMarkers', () => {
    it('shows grade, CK, certificates and class placement in the class context only', () => {
        expect(getDogRowMarkers(dog)).toEqual({
            grade: 'EXCELLENT', hasCk: true, awards: ['CACIB', 'CAC'], classPlacement: 1, sexPlacement: null,
        });
    });

    it('shows only BIK in the sex context and only BIR/BIM in the breed context', () => {
        expect(getDogRowMarkers(dog, DOG_ROW_CONTEXT.SEX)).toEqual({
            grade: null, hasCk: false, awards: [], classPlacement: null, sexPlacement: 2,
        });
        expect(getDogRowMarkers(dog, DOG_ROW_CONTEXT.BREED)).toEqual({
            grade: null, hasCk: false, awards: ['BIR'], classPlacement: null, sexPlacement: null,
        });
    });
});
