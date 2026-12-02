import { useState } from 'react';

export default function Accordion({ title, defaultOpen = false, children }) {
    const [open, setOpen] = useState(defaultOpen);

    return (
        <div className="accordion">
            <button
                className="accordion__header"
                onClick={() => setOpen(o => !o)}
                aria-expanded={open}
            >
                <span>{title}</span>
                <span className={`accordion__chevron ${open ? 'is-open' : ''}`}>▾</span>
            </button>
            {open && <div className="accordion__body">{children}</div>}
        </div>
    );
}