import ExternalLink from '../../components/ExternalLink.jsx';
import DefinitionList from '../../components/DefinitionList.jsx';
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
    // Ring, tid og dommere vises som term/værdi-par ligesom på hundesiden.
    // Tomme værdier giver null og filtreres væk af DefinitionList.
    const facts = [
        ringName && { term: 'Ring', description: <RingBadge ringName={ringName} /> },
        plannedStart && {
            term: 'Tid',
            description: <TimeBadge planned={plannedStart} className="badge badge--light" />,
        },
        judges.length > 0 && {
            term: judges.length > 1 ? 'Dommere' : 'Dommer',
            description: judges.map(j => j.name).join(', '),
        },
    ];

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

                <DefinitionList items={facts} className="breed-header__facts" />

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
