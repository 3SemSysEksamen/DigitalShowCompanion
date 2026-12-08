import Button from './Button';
import LocationBadge from './LocationBadge';
import { formatClock } from '../utils/time';

// ring = RingListItemDTO: { ringId, ringName, location: RingLocationDTO, plannedStart, breedNames }
export default function RingCard({ ring }) {
    return (
        <article className="ring-card">
            <LocationBadge label={ring.location.ringLocationName} />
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
                onClick={() => { window.location.hash = `/ring/${ring.ringId}`; }}
            >
                Gå til ringen
            </Button>
        </article>
    );
}
