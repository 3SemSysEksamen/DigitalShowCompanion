import Badge from './Badge';
import FollowButton from './FollowButton';
import TimeBadge from './badge/TimeBadge.jsx';
import DogRowCritique from './DogRowCritique.jsx';
import { useShowDayId } from '../context/ShowDayContext.jsx';
import PlacementBadge from './badge/PlacementBadge.jsx';
import { PLACEMENT_KIND } from './badge/placementLabel.js';
import { DOG_ROW_CONTEXT, getDogRowMarkers } from './dogRowMarkers.js';

// isWinner (valgfri): markerer rækken som vinder med en farvet streg i venstre kant.
// winnerLabel (valgfri): kort tekst over navnet, fx "BIR". Giver også stregen.
// context (valgfri): hvor rækken vises – styrer hvilke badges der vises (se dogRowMarkers.js).
export default function DogRow({
    dog, estimate, isFollowing, onToggleFollow, isWinner = false, winnerLabel, context = DOG_ROW_CONTEXT.CLASS,
}) {
    const showFollow = Boolean(onToggleFollow);
    const isJudged = Boolean(dog.grade || dog.judgedAt);
    const showDayId = useShowDayId();
    const dogId = dog.id ?? dog.dogId;
    const isAbsent = Boolean(dog.absent);
    const canNavigate = Boolean(dogId);
    const markers = getDogRowMarkers(dog, context);
    const hasPlacement = Boolean(markers.classPlacement || markers.sexPlacement);

    const critique = dog.critique ?? dog.judging?.critique ?? null;
    const judgedAt = dog.judgedAt ?? dog.judging?.judgedAt ?? null;

    function goToDog() {
        if (showDayId) {
            window.location.hash = `/showday/${showDayId}/dog/${dogId}`;
        } else {
            window.location.hash = `/dog/${dogId}`;
        }
    }

    // Tastatur: Enter/mellemrum åbner hunden — men kun når selve rækken har fokus,
    // ikke når fokus står på follow-knappen inde i rækken (keydown bobler op hertil).
    function handleKeyDown(event) {
        if (event.target !== event.currentTarget) return;
        if (event.key === 'Enter' || event.key === ' ') {
            event.preventDefault();
            goToDog();
        }
    }

    return (
        <li
            className={`dog-row${canNavigate ? ' dog-row--clickable' : ''}${isWinner || winnerLabel ? ' dog-row--winner' : ''}`}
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
                    {winnerLabel && <span className="dog-row__winner-note">{winnerLabel}</span>}
                    <p className="dog-row__name">{dog.name}</p>

                    {/* NY -> tidsstempel som component */}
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
                        {markers.grade && <Badge type={markers.grade}>{dog.gradeLabel ?? markers.grade}</Badge>}
                        {markers.hasCk && <Badge type="CK">CK</Badge>}
                        {markers.awards.map(award => (
                            <Badge key={award} type={award} />
                        ))}
                        {/* Kritikken vises i alle kontekster */}
                        <DogRowCritique critique={critique} judgedAt={judgedAt} />
                    </p>
                </div>
            </div>

            {(showFollow || hasPlacement) && (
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
                    {hasPlacement && (
                        <div className="dog-row__placements">
                            <PlacementBadge place={markers.classPlacement} />
                            <PlacementBadge place={markers.sexPlacement} kind={PLACEMENT_KIND.SEX} />
                        </div>
                    )}
                </div>
            )}

        </li>
    );
}