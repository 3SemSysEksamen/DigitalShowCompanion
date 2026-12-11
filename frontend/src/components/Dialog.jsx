import { cloneElement, useRef } from 'react';

/**
 * Native HTML <dialog>-modal.
 *
 * Fordele frem for en hjemmebygget modal:
 *   - Fokus-fælde, ESC-luk og backdrop kommer gratis fra browseren.
 *   - Ligger i top-layer, så z-index-problemer forsvinder.
 *
 * Triggeren sendes som prop og får automatisk en onClick, der åbner
 * modalen. En eksisterende onClick på triggeren bevares.
 *
 * Klik på baggrunden (backdrop) lukker modalen. Klik inde i indholdet
 * bobler op til <dialog>, men e.target er da ikke <dialog> selv, så
 * vi lukker ikke ved et uheld.
 */

export default function Dialog({ trigger, title, children, className = '' }) {
    const ref = useRef(null);

    const open = () => ref.current?.showModal();
    const close = () => ref.current?.close();

    const onBackdropClick = (e) => {
        if (e.target === ref.current) close();
    };

    // RETTET: Undgå at læse trigger.props under render
    const triggerWithHandler = trigger
        ? cloneElement(trigger, {
            onClick: (e) => {
                if (trigger.props.onClick) trigger.props.onClick(e);
                open();
            },
        })
        : null;

    return (
        <>
            {triggerWithHandler}

            <dialog
                ref={ref}
                className={`dialog ${className}`.trim()}
                onClick={onBackdropClick}
            >
                <header className="dialog__header">
                    <h2>{title}</h2>
                    <button
                        type="button"
                        className="btn btn--outline"
                        onClick={close}
                        aria-label="Luk"
                    >
                        Luk
                    </button>
                </header>
                {children}
            </dialog>
        </>
    );
}