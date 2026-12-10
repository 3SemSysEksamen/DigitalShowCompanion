import Button from './Button';
import LocationBadge from './LocationBadge';
import { formatClock } from '../utils/time';
import FollowButton from './FollowButton.jsx';

// ring = RingListItemDTO: { ringId, ringName, location: RingLocationDTO, plannedStart, breedNames }
export default function RingCard({ ring, showDayId, isFollowing, onToggleFollow }) {
    return (
        <article className="ring-card">
            <div className="ring-card__actions">
                <FollowButton
                    isFollowing={isFollowing}
                    onClick={() => onToggleFollow(ring.ringId)}
                />

                <LocationBadge
                    label={ring.location.ringLocationName}
                />
            </div>

            <header className="ring-card__header">
                <p className="ring-card__start">Start kl. {formatClock(ring.plannedStart)}</p>
                <h3 className="ring-card__title">{ring.ringName}</h3>
            </header>

            <ul className="ring-card__breed-list">
                {ring.breedNames.map(breed => (
                    <li key={breed}>{breed}</li>
                ))}
            </ul>

            <Button
                className="ring-card__btn"
                onClick={() => {
                    window.location.hash = `/showday/${showDayId}/ring/${ring.ringId}`;
                }}
            >
                Gå til ringen
            </Button>
        </article>
    );
}
