// Toppen af racesiden: billede, navn, ring, starttid, dommer og link.
export default function BreedHeader({ name, imageUrl, ringName, plannedStart, judges = [], aboutUrl }) {
    return (
        <header className="breed-header">
            {imageUrl && <img className="breed-header__image" src={imageUrl} alt={name} />}

            <div className="breed-header__info">
                <h1>{name}</h1>

                <div className="ring-header__meta">
                    {ringName && <span className="badge badge--primary">{ringName}</span>}
                    {plannedStart && <span className="badge badge--light">Start kl {plannedStart}</span>}
                </div>

                {judges.length > 0 && <p className="text-muted">Dommer: {judges.join(', ')}</p>}

                {aboutUrl && (
                    <a className="breed-header__link" href={aboutUrl} target="_blank" rel="noreferrer">
                        › Om racen
                    </a>
                )}
            </div>
        </header>
    );
}
