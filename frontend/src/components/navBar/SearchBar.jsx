import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router';
import { search } from '../../api/SearchApi.js';

// Oversætter backendens type til dansk tekst i dropdown
const TYPE_LABELS = { GROUP: 'Gruppe', BREED: 'Race', RING: 'Ring', DOG: 'Hund', SHOW: 'Udstilling'};
const MIN_LENGTH = 2;

export default function SearchBar({ showDayId }) {
    const [query, setQuery] = useState('');
    const [results, setResults] = useState([]);
    const [open, setOpen] = useState(false);
    const containerRef = useRef(null);
    const navigate = useNavigate();

    // 1) Hent forslag, men vent 300 ms efter sidste tastetryk (debounce)
    useEffect(() => {
        if (query.trim().length < MIN_LENGTH) {
            setResults([]);
            return;
        }

        let cancelled = false;
        const timer = setTimeout(() => {
            search(showDayId, query.trim())
                .then(data => {
                    if (!cancelled) {
                        setResults(data);
                        setOpen(true);
                    }
                })
                .catch(() => {
                    if (!cancelled) setResults([]);
                });
        }, 300);

        return () => {
            cancelled = true;
            clearTimeout(timer);
        };
    }, [query, showDayId]);

    // 2) Luk dropdown ved klik udenfor søgefeltet
    useEffect(() => {
        function handleClickOutside(e) {
            if (containerRef.current && !containerRef.current.contains(e.target)) {
                setOpen(false);
            }
        }
        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, []);

    // 3) Klik på et forslag: naviger og nulstil
    function handleSelect(result) {
        navigate(result.link);
        setQuery('');
        setResults([]);
        setOpen(false);
    }

    const placeholder = showDayId
        ? 'Søg i kataloget, gruppe, race, ring eller hund'
        : 'Søg udstilling eller race';

    return (
        <div className="search-bar" role="search" ref={containerRef}>
            <label htmlFor="global-search" className="visually-hidden">Søg</label>
            <input
            id="global-search"
            type="search"
            className="search-bar__input"
            autoComplete="off"
            value={query}
            placeholder={placeholder}
            onChange={e => setQuery(e.target.value)}
            onFocus={() => results.length > 0 && setOpen(true)}
            onKeyDown={e => e.key === 'Escape' && setOpen(false)}
            />

            {open && query.trim().length >= MIN_LENGTH && (
                <ul className="search-bar__dropdown">
                    {results.length === 0 ? (
                        <li className="search-bar__empty">Ingen resultater</li>
                    ) : (
                        results.map(r => (
                            <li key={`${r.type}-${r.id}`}>
                                <button type="button" className="search-bar__item" onClick={() => handleSelect(r)}>
                                    <span className="search-bar__type">{TYPE_LABELS[r.type]}</span>
                                    {r.label}
                                </button>
                            </li>
                        ))
                    )}
                </ul>
            )}
        </div>
    );
}