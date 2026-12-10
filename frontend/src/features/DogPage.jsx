import Profile from "../components/Profile.jsx"
import { toImageSrc } from "../utils/imageSrc.js"
import Badge from "../components/Badge.jsx";
import RingCard from "../components/RingCard.jsx";

export default function DogPage({ dog, defaultOpen = false }) {
    // ÆNDRET: Blob-konstruktionen er fjernet. toImageSrc returnerer
    // null hvis der ikke er et billede — vi håndterer det i JSX'en.
    const imageSrc = toImageSrc(dog.picture)
    let badges = []
    if(dog.judgings){
        dog.judgings.forEach((judging) => {badges.push(judging.grade)})
    }
    let rings = []
    if(dog.DogShowingDTO){
        dog.DogShowingDTO.forEach((dogShowing) => {rings.push(dogShowing.ringName)})
    }
    const header =(dog.nickname)? dog.name + " - " + dog.nickname : dog.name

    return (
        <Profile title={header}>
            {/* ÆNDRET: img fik et rigtigt src-attribut. Før sad URL'en i alt. */}
            {imageSrc
                ? <img src={imageSrc} alt={dog.name} />
                : <p className="text-muted">Intet billede</p>}
            {badges.map((badge, index) => (<Badge key={index} type={badge}></Badge>))}
            {rings.map((ring, index) => (<RingCard key={index} type={ring}></RingCard>))}

            <p>Født: {dog.birthDate}</p>
            <p>Køn: {dog.Sex}</p>
            <p>Race: {dog.breed}</p>

            {dog.judgings.map((judging, index) => (
                <p key={index} className="dog-page__critique">Bedømmelse fra klokken&nbsp;
                    { new Date(judging.judgedAt).toLocaleTimeString() } <br/>
                    {judging.critique}
                </p>))}

            <p>Telefon til opdrætter: {dog.breeder.phone}</p>
        </Profile>
    );
}