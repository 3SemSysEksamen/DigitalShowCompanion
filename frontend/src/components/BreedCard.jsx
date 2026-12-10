import RingBadge from './RingBadge';

const PLACEHOLDER = '/placeholder-dog.png';

// breed = BreedViewDTO: { id, name, imageUrl, rings: string[] }
export default function BreedCard({ breed }) {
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
                {breed.name} <span aria-hidden>›</span>
            </h3>
            <p className="breed-card__desc">
                Brødtekst om racen. Brødtekst BrødtekstBrødtekstBrødtekstBrødtekst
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