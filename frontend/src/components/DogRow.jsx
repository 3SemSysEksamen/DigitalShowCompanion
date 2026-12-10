import Badge from './Badge';
import FollowButton from './FollowButton';
import { formatJudgedTime } from '../utils/time';
import { useShowDayId } from '../context/ShowDayContext.jsx';

export default function DogRow({ dog, isFollowing, onToggleFollow }) {
    // Hvis onToggleFollow er givet, ved vi at vi er på race-siden.
    // Hvis ikke, er vi på ring-siden.
    const showFollow = Boolean(onToggleFollow);
    const isJudged = Boolean(dog.grade || dog.judgedAt);
    const showDayId = useShowDayId();
    // Racesiden giver `id` (via toDogRow), ringsiden giver `dogId` (RingDogDTO).
    const dogId = dog.id ?? dog.dogId;

    // Rækken er kun klikbar hvis vi kender både dag og hund (fx ikke i StyleGuide).
    const canNavigate = Boolean(showDayId && dogId);

    function goToDog() {
        window.location.hash = `/showday/${showDayId}/dog/${dogId}`;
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
                    <p className="dog-row__markers">
                        {dog.grade && <Badge type={dog.grade}>{dog.gradeLabel ?? dog.grade}</Badge>}
                        {dog.hasCk && <Badge type="CK">CK</Badge>}
                        {dog.critique && <span className="marker-critique">Kritik</span>}
                    </p>
                    {dog.judgedAt && (
                        <p className="dog-row__judged text-muted">
                            Bedømt kl <time dateTime={dog.judgedAt}>{formatJudgedTime(dog.judgedAt)}</time>
                        </p>
                    )}
                    {!isJudged && dog.plannedEntrance && (
                        <p className="dog-row__status text-muted">
                            Kl {dog.plannedEntrance} · Ej bedømt endnu
                        </p>
                    )}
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