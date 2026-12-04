import Button from './Button';

export default function RingCard({ ring }) {
    return (
        <article className="ring-card">
            <header className="ring-card__header">
                <h3 className="ring-card__title">{ring.name}</h3>
                <p className="text-muted">Start kl. {ring.startTime}</p>
            </header>

            <ul className="ring-card__breed-list">
                {ring.breeds.map(breed => (
                    <li key={breed}>{breed}</li>
                ))}
            </ul>

            <Button className="ring-card__btn">Gå til ringen</Button>
        </article>
    );
}