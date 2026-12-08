import Badge from './Badge';
import FollowButton from './FollowButton';

// DUPLIKERET AF DOGROW - slettes ?
// Præsentationskomponent: ved ikke HVORDAN man følger en hund,
// den viser bare isFollowing og kalder onToggleFollow når der klikkes.
export default function DogSummaryRow({ dog, isFollowing = false, onToggleFollow }) {
    const isJudged = Boolean(dog.grade || dog.judgedAt);

    return (
        <article className="dog-row">
            <div className="dog-row__info">
                <span className="dog-row__cat-num">{dog.catalogueNumber}</span>
                <div>
                    <div className="dog-row__name">{dog.name}</div>

                    {isJudged ? (
                        <div className="dog-row__markers">
                            {dog.grade && <Badge type={dog.grade}>{dog.gradeLabel ?? dog.grade}</Badge>}
                            {dog.hasCk && <Badge type="CK">CK</Badge>}
                            {dog.critique && <span className="marker-critique">Kritik</span>}
                        </div>
                    ) : (
                        <div className="dog-row__status text-muted">
                            {dog.plannedEntrance && `Kl ${dog.plannedEntrance} · `}Ej bedømt endnu
                        </div>
                    )}
                </div>
            </div>

            {onToggleFollow && (
                <div className="dog-row__actions">
                    <FollowButton isFollowing={isFollowing} onClick={() => onToggleFollow(dog.id)} />
                </div>
            )}
        </article>
    );
}
