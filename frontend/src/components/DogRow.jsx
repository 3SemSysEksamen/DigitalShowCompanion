import Badge from './Badge';
import FollowButton from './FollowButton';
import TimeBadge from './badge/TimeBadge.jsx';
import { useShowDayId } from '../context/ShowDayContext.jsx';

export default function DogRow({ dog, estimate, isFollowing, onToggleFollow }) {
    const showFollow = Boolean(onToggleFollow);
    const isJudged = Boolean(dog.grade || dog.judgedAt);
    const showDayId = useShowDayId();
    const dogId = dog.id ?? dog.dogId;

    // Rækken er klikbar hvis vi har et dogId.
    // Hvis vi er på en showday, går vi til den specifikke dag. Ellers til den globale profil.
    const canNavigate = Boolean(dogId);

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
            event.preventDefault(); // undgå at mellemrum scroller siden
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

                    {/* NY -> tidsstempel som component */}
                    <div className="dog-row__status">
                        <TimeBadge
                            planned={dog.plannedEntrance}
                            estimated={estimate?.estimatedEntrance}
                            isJudged={isJudged}
                            judgedAt={dog.judgedAt}
                        />
                        {!isJudged && <span className="text-muted"> · Ej bedømt endnu</span>}
                    </div>

                    <p className="dog-row__markers">
                        {dog.grade && <Badge type={dog.grade}>{dog.gradeLabel ?? dog.grade}</Badge>}
                        {dog.hasCk && <Badge type="CK">CK</Badge>}

                        {/* NYT: Render eventuelle andre præmieringer fra awards-arrayet */}
                        {dog.awards?.filter(a => a !== 'CK').map(award => (
                            <Badge key={award} type={award} />
                        ))}

                        {dog.critique && <span className="marker-critique">Kritik</span>}
                    </p>
                </div>
            </div>

            {showFollow && (
                <div className="dog-row__actions">
                    <FollowButton
                        isFollowing={isFollowing}
                        onClick={(event) => {
                            // Stop klikket her, så rækkens onClick ikke også navigerer væk.
                            event.stopPropagation();
                            onToggleFollow(dog.id);
                        }}
                    />
                </div>
            )}

        </li>
    );
}