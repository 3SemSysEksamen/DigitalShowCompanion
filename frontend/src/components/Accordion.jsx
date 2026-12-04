import { useState, useId } from 'react';

export default function Accordion({ title, trailing, defaultOpen = false, children }) {
    const [open, setOpen] = useState(defaultOpen);
    const contentId = useId(); // content ID for accessibility -> lader skærmlæsere osv se indholdet

    return (
        <section className="accordion">
            <button
                className="accordion__header"
                onClick={() => setOpen(o => !o)}
                aria-expanded={open}
                aria-controls={contentId}
            >
                <span>{title}</span>
                <div className="accordion__header-right">
                    {trailing && <span className="accordion__trailing-text">{trailing}</span>}
                    <span className={`accordion__chevron ${open ? 'is-open' : ''}`} aria-hidden="true">▾</span>
                </div>
            </button>
            {open && (
                <div className="accordion__body" id={contentId}>
                    {children}
                </div>
            )}
        </section>
    );
}