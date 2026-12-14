import Badge from './Badge';
import FollowButton from './FollowButton';
import TimeBadge from './badge/TimeBadge.jsx';
import DogRowCritique from './DogRowCritique.jsx';
import { useShowDayId } from '../context/ShowDayContext.jsx';
import PlacementBadge from './badge/PlacementBadge.jsx';
import Rosette, { isRosette } from './badge/Rosette.jsx';

export default function DogRow({ dog, estimate, isFollowing, onToggleFollow }) {
    const showFollow = Boolean(onToggleFollow);
    const isJudged = Boolean(dog.grade || dog.judgedAt);
    const showDayId = useShowDayId();
    const dogId = dog.id ?? dog.dogId;
    const isAbsent = Boolean(dog.absent);
    const canNavigate = Boolean(dogId);
    const hasPlacement = Boolean(dog.classPlacement || dog.sexPlacement);

    // BIR, BIM, bedste baby/hvalp vises som roset; resten (CAC, CACIB osv.) som tekst-badge
    const awards = (dog.awards ?? []).filter(a => a !== 'CK');
    const rosettes = awards.filter(isRosette);
    const textAwards = awards.filter(a => !isRosette(a));

    const critique = dog.critique ?? dog.judging?.critique ?? null;
    const judgedAt = dog.judgedAt ?? dog.judging?.judgedAt ?? null;

    function goToDog() {
        if (showDayId) {
            window.location.hash = `/showday/${showDayId}/dog/${dogId}`;
        } else {
            window.location.hash = `/dog/${dogId}`;
        }
    }

    function handleKeyDown(event) {
        if (event.target !== event.currentTarget) return;
        if (event.key === 'Enter' || event.key === ' ') {
            event.preventDefault();
            goToDog();
        }
    }

    return (
        <li
            className={`dog-row${canNavigate ? ' dog-row--clickable' : ''}`}
            {...(canNavigate && {
                onClick: goToDog,
                onKeyDown: handleKeyDown,
                role: 'link',
                tabIndex: 0,
                'aria-label': `Gå til ${dog.name}`,
            })}
        >
            <div className="dog-row__info">
                <span className="dog-row__cat-num">{dog.catalogueNumber ?? '---'}</span>
                <div className="dog-row__details">
                    <p className="dog-row__name">{dog.name}</p>

                    <div className="dog-row__status">
                        {isAbsent ? (
                            <span className="badge badge--absent">Ikke mødt</span>
                        ) : (
                            <>
                                <TimeBadge
                                    planned={dog.plannedEntrance}
                                    estimated={estimate?.estimatedEntrance}
                                    actual={dog.actualEntrance}
                                    isJudged={isJudged}
                                    judgedAt={dog.judgedAt}
                                />
                                {!isJudged && <span className="text-muted"> · Ej bedømt endnu</span>}
                            </>
                        )}
                    </div>

                    <p className="dog-row__markers">
                        {dog.grade && <Badge type={dog.grade}>{dog.gradeLabel ?? dog.grade}</Badge>}
                        {dog.hasCk && <Badge type="CK">CK</Badge>}
                        {textAwards.map(award => (
                            <Badge key={award} type={award} />
                        ))}
                        <DogRowCritique critique={dog.critique} judgedAt={dog.judgedAt}>Kritik</DogRowCritique>
                    </p>
                </div>
            </div>

            {(showFollow || hasPlacement || rosettes.length > 0) && (
                <div className="dog-row__actions">
                    {showFollow && (
                        <FollowButton
                            isFollowing={isFollowing}
                            onClick={(event) => {
                                event.stopPropagation();
                                onToggleFollow(dogId);
                            }}
                        />
                    )}
                    {(hasPlacement || rosettes.length > 0) && (
                        <div className="dog-row__placements">
                            {rosettes.map(award => (
                                <Rosette key={award} type={award} size={40} />
                            ))}
                            <PlacementBadge place={dog.classPlacement} />
                            <PlacementBadge place={dog.sexPlacement} label={`BIK ${dog.sexPlacement}`} />
                        </div>
                    )}
                </div>
            )}
        </li>
    );
}