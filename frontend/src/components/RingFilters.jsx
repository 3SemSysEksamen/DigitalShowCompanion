// Hal-filtre på ringoversigten. Ren præsentationskomponent:
// siden ejer state'en (selected) og sender handlers ned.
// evt fieldset og legend i stedet for div? Virker nu, kan rettes senere.
export default function RingFilters({ locations, selected, onToggle, onClear }) {
    return (
        <div className="ring-filters" role="group" aria-label="Filtrer efter hal">
            <button
                type="button"
                className="ring-filters__button ring-filters__clear"
                onClick={onClear}
            >
                Ryd filtre
            </button>

            {locations.map(location => {
                const isActive = selected.includes(location);
                return (
                    <button
                        key={location}
                        type="button"
                        aria-pressed={isActive}
                        className={`ring-filters__button ${isActive ? 'ring-filters__button--active' : ''}`}
                        onClick={() => onToggle(location)}
                    >
                        {location}
                    </button>
                );
            })}
        </div>
    );
}