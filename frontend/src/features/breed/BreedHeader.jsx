import ExternalLink from '../../components/ExternalLink.jsx'; // Juster sti hvis nødvendigt

export default function BreedHeader({
                                        name,
                                        imageUrl,
                                        ringName,
                                        plannedStart,
                                        judges = [],
                                        aboutUrl,
                                        description // NYT: Modtager beskrivelse fra BreedDTO
                                    }) {
    return (
        <header className="breed-header">
            {imageUrl && <img className="breed-header__image" src={imageUrl} alt={name} />}

            <div className="breed-header__info">
                <h1>{name}</h1>

                {/* NYT: Kort beskrivelse af racen under titlen */}
                {description && (
                    <p className="breed-header__description text-muted">
                        {description}
                    </p>
                )}

                <div className="ring-header__meta">
                    {ringName && <span className="badge badge--primary">{ringName}</span>}
                    {plannedStart && <span className="badge badge--light">Start kl {plannedStart}</span>}
                </div>

                {judges.length > 0 && (
                    <p className="text-muted">
                        Dommer{judges.length > 1 ? 'e' : ''}: {judges.map(j => j.name).join(', ')}
                    </p>
                )}

                {/* NYT: Link til koebhund.dk via ExternalLink. Vi fjerner https:// for visuel renhed */}
                {aboutUrl && (
                    <p className="breed-header__link-wrapper">
                        <ExternalLink href={aboutUrl} className="breed-header__link">
                            Læs mere om racen på {aboutUrl.replace(/^https?:\/\//, '').split('/')[0]}
                        </ExternalLink>
                    </p>
                )}
            </div>
        </header>
    );
}