import Profile from "../components/Profile.jsx"
import { toImageSrc } from "../utils/imageSrc.js"

export default function DogPage({ dog, defaultOpen = false }) {
    // ÆNDRET: Blob-konstruktionen er fjernet. toImageSrc returnerer
    // null hvis der ikke er et billede — vi håndterer det i JSX'en.
    const imageSrc = toImageSrc(dog.picture)

    const header = dog.name + " - " + dog.nickName

    return (
        <Profile title={header}>
            {/* ÆNDRET: img fik et rigtigt src-attribut. Før sad URL'en i alt. */}
            {imageSrc
                ? <img src={imageSrc} alt={dog.name} />
                : <p className="text-muted">Intet billede</p>}
            <p>{dog.birthDate}</p>
            <p>{dog.sex}</p>
        </Profile>
    );
}