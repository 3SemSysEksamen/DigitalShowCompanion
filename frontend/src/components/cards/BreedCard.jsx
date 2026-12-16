import { Link } from 'react-router';
import RingBadge from '../badge/RingBadge.jsx';
import {useShowDayId} from "../../context/ShowDayContext.jsx";

const PLACEHOLDER = '/placeholder-dog.png';

// breed = BreedViewDTO: { id, name, imageUrl, rings: string[] }
export default function BreedCard({ breed }) {
    const showDayId = useShowDayId();

    return (
        <article className="breed-card">
            <img
                className="breed-card__image"
                src={breed.imageUrl ?? PLACEHOLDER}
                alt={breed.name}
                onError={(e) => {
                    e.currentTarget.onerror = null;
                    e.currentTarget.src = PLACEHOLDER;
                }}
            />
            <h3 className="breed-card__title">
                <Link to={`/showday/${showDayId}/breed/${breed.id}`}>
                    {breed.name} <span aria-hidden>›</span>
                </Link>
            </h3>
            <p className="breed-card__desc">
            </p>
            {/* NYT: ?? [] så kortet ikke crasher hvis rings mangler */}
            <ul className="breed-card__rings">
                {(breed.rings ?? []).map(ring => (
                    <li key={ring}><RingBadge label={ring} /></li>
                ))}
            </ul>
        </article>
    );
}