import Badge from './Badge';
import FollowButton from './FollowButton';
import { formatJudgedTime } from '../utils/time';

export default function DogRow({ dog, isFollowing, onToggleFollow }) {
    // Hvis onToggleFollow er givet, ved vi at vi er på race-siden.
    // Hvis ikke, er vi på ring-siden.
    const showFollow = Boolean(onToggleFollow);
    const isJudged = Boolean(dog.grade || dog.judgedAt);

    return (
        <li className="dog-row">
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
                    <FollowButton isFollowing={isFollowing} onClick={() => onToggleFollow(dog.id)} />
                </div>
            )}
        </li>
    );
}