import { useNavigate } from "react-router";
import Badge from "../Badge.jsx";
import FollowButton from "../FollowButton.jsx";

export default function DogCard({ dog, onUnfollow }) {
    const entry = dog.entry;
    const navigate = useNavigate();

    let sexClass = `dog-card--female`;
    if (dog.sex === `M`) {
        sexClass = `dog-card--male`;
    }

    // (kommende udstilling, ellers seneste). 0 kun hvis hunden aldrig har udstillet.
    function goToDog() {
        const showDayId = dog.showDayId ?? 0;
        navigate(`/showday/${showDayId}/dog/${dog.id}`);
    }

    return (
        <article className={`dog-card dog-card--clickable ${sexClass}`} onClick={goToDog}>

            {onUnfollow && (
                <div className="dog-card__follow">
                    <FollowButton
                        isFollowing={true}
                        onClick={(event) => {
                            // stop klikket her, så kortets onClick ikke også åbner hunden
                            event.stopPropagation();
                            onUnfollow(dog);
                        }}
                    />
                </div>
            )}

            {dog.imageUrl
                ? <img className="dog-card__image" src={dog.imageUrl} alt={dog.name} />
                : <div className="dog-card__image dog-card__image--empty">Intet billede</div>}

            <h3 className="dog-card__name">
                {entry && entry.catalogueNumber && (
                    <span className="dog-card__cat-num">
                        #{String(entry.catalogueNumber).padStart(3, `0`)}
                    </span>
                )}
                {dog.name}
            </h3>

            {dog.nickname && <p>{dog.nickname}</p>}
            <p>{dog.breed}</p>

            {entry ? (
                <>
                    <p className="dog-card__detail">Klasse: {entry.dogClass}</p>
                    <p className="dog-card__detail">{entry.ringName}</p>

                    <span className={entry.judged ? `status-badge status-badge--judged` : `status-badge`}>
                        {entry.judged ? `Bedømt` : `Ikke bedømt`}
                    </span>

                    {/* NYT: ?? [] så kortet ikke crasher hvis awards mangler.
                        Det skete ikke i den nuværende mock, men backend kan
                        returnere null i stedet for tom liste. */}
                    {(entry.awards ?? []).length > 0 && (
                        <div className="dog-card__certificates">
                            {entry.awards.map((award) => (
                                <Badge key={award} type={award}>
                                    {award.replaceAll(`_`, ` `)}
                                </Badge>
                            ))}
                        </div>
                    )}
                </>
            ) : (
                <p className="dog-card__muted">Ikke tilmeldt en kommende udstilling</p>
            )}
        </article>
    );
}