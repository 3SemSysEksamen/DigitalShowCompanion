import RingBadge from './RingBadge';

export default function BreedCard({ breed }) {
    // antaget picture er en base64 string fra backend? spørg iso
    // hvis vi bruger mimetype:
    // const imgSrc = breed.picture && breed.pictureMimeType
      //  ? `data:${breed.pictureMimeType};base64,${breed.picture}`
        // : null;

    const imgSrc = breed.picture
        ? `data:image/jpeg;base64,${breed.picture}`
        : '/placeholder-dog.png'; // placeholder

    return (
        <article className="breed-card">
            <img src={imgSrc} alt={breed.name} className="breed-card__image" />
            <h3 className="breed-card__title">
                {breed.name} <span aria-hidden>›</span>
            </h3>
            <p className="breed-card__desc">
                Brødtekst om racen. Brødtekst BrødtekstBrødtekstBrødtekstBrødtekst
            </p>
            <div className="breed-card__rings">
                {breed.rings.map(ring => (
                    <RingBadge key={ring} label={ring} />
                ))}
            </div>
        </article>
    );
}