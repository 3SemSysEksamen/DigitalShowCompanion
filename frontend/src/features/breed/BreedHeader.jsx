import ExternalLink from '../../components/ExternalLink.jsx';
import TimeBadge from "../../components/badge/TimeBadge.jsx";
import RingBadge from "../../components/badge/RingBadge.jsx";

export default function BreedHeader({
                                        name,
                                        imageUrl,
                                        ringName,
                                        plannedStart,
                                        judges = [],
                                        aboutUrl,
                                        description // NYT: Modtager beskrivelse fra BreedDTO
                                    }) {
    // Headeren genbruger .profile-kortet (hvid flade, skygge, afrundede hjørner),
    // så teksten ikke flyder direkte på sidens baggrund (#148).
    return (
        <header className="breed-header profile">
            {imageUrl && <img className="breed-header__image" src={imageUrl} alt={name} />}

            <div className="breed-header__info">
                <h1>{name}</h1>

                {/* NYT: Kort beskrivelse af racen under titlen */}
                {description && (
                    <p className="breed-header__description text-muted">
                        {description}
                    </p>
                )}

                {/* Badges på én række uden "Ring:"/"Tid:", da badgen selv siger, hvad den er (review på #177) */}
                <div className="ring-header__meta">
                    {ringName && <RingBadge ringName={ringName} />}
                    {plannedStart && (
                        <TimeBadge planned={plannedStart} className="badge badge--light" />
                    )}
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
