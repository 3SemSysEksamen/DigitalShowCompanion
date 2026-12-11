import { Fragment } from 'react';

/**
 * <dl> med term/description-par.
 *
 * Forventer `items: { term, description }[]`.
 * Fuldstændigt tomme items (null/undefined) filtreres væk — så kaldere
 * kan bygge listen betinget uden selv at skulle filtrere.
 *
 * Bemærk: hvis en description er tom streng, vises den alligevel.
 * Det er bevidst — nogle gange vil man vise en term med en tom værdi.
 */

export default function DefinitionList({ items = [], className = '' }) {
    const visible = items.filter(Boolean);
    if (visible.length === 0) return null;

    return (
        <dl className={`definition-list ${className}`.trim()}>
            {visible.map((item, i) => (
                <Fragment key={i}>
                    <dt>{item.term}</dt>
                    <dd>{item.description}</dd>
                </Fragment>
            ))}
        </dl>
    );
}