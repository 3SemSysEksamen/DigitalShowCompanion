import { useNavigate } from 'react-router';
import Button from '../Button.jsx';
import LocationBadge from '../badge/LocationBadge.jsx';
import TimeBadge from '../badge/TimeBadge.jsx'; // Tilføjet
import { formatClock } from '../../utils/time.js';
import FollowButton from '../FollowButton.jsx';
import { useShowDayId } from '../../context/ShowDayContext.jsx';

export default function RingCard({ ring, isFollowing, onToggleFollow }) {
    const showDayId = useShowDayId();
    const navigate = useNavigate();

    // NYT: Guard mod manglende showDayId (f.eks. i StyleGuide)
    const handleNavigate = () => {
        if (showDayId) {
            navigate(`/showday/${showDayId}/ring/${ring.ringId}`);
        } else {
            console.warn("Kan ikke navigere til ring uden showDayId");
            // Alternativt: navigate(`/ring/${ring.ringId}`); (hvis I vil understøtte det)
        }
    };

    return (
        <article className="ring-card">
            <div className="ring-card__actions">
                <FollowButton
                    isFollowing={isFollowing}
                    onClick={() => onToggleFollow(ring.ringId)}
                />
                <LocationBadge label={ring.location.ringLocationName} />
            </div>

            <header className="ring-card__header">
                {/* NYT: TimeBadge i stedet for statisk tekst */}
                <div className="ring-card__start">
                    <TimeBadge planned={formatClock(ring.plannedStart)} />
                </div>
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
                    navigate(`/showday/${showDayId}/ring/${ring.ringId}`);
                }}
            >
                Gå til ringen
            </Button>
        </article>
    );
}