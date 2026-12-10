import Profile from "../components/Profile.jsx"
import { toImageSrc } from "../utils/imageSrc.js"
import Badge from "../components/Badge.jsx";
import RingBadge from "../components/RingBadge.jsx";
//TODO: RingBadge needs to render properly, critique needs conditional rendering
///#/showday/2/dog/2 for Dog with judgings but no upcoming showings
///#/showday/8/dog/38 for Dog with upcoming showings but no judgings
export default function DogPage({ dog, defaultOpen = false }) {
    // ÆNDRET: Blob-konstruktionen er fjernet. toImageSrc returnerer
    // null hvis der ikke er et billede — vi håndterer det i JSX'en.
    const imageSrc = toImageSrc(dog.picture)
    let badges = []
    if(dog.judgings[0].grade !== null){
        dog.judgings.forEach((judging) => {badges.push(judging.grade)})
    }
    let rings = []
    if(dog.dogShowingDTOList.length !== 0){
        dog.dogShowingDTOList.forEach((dogShowing) => {rings.push(dogShowing.ringName)})
    }
    const header =(dog.nickname)? dog.name + " - " + dog.nickname : dog.name

    return (
        <Profile title={header}>
            {/* ÆNDRET: img fik et rigtigt src-attribut. Før sad URL'en i alt. */}
            {imageSrc
                ? <img src={imageSrc} alt={dog.name} />
                : <p className="text-muted">Intet billede</p>}
            {/*rendering of award badges*/}
            {badges.map((badge, index) => (<Badge key={index} type={badge}></Badge>))}
            {/*rendering of ring badges*/}
            {rings.map((ring, index) => (<RingBadge key={index} type={ring}></RingBadge>))}

            <p>Født: {dog.birthDate}</p>
            <p>Køn: {dog.Sex}</p>
            <p>Race: {dog.breed}</p>

            {/*critique rendering*/}
            {dog.judgings.map((judging, index) => (
                <p key={index} className="dog-page__critique">Bedømmelse fra klokken&nbsp;
                    { new Date(judging.judgedAt).toLocaleTimeString() } <br/>
                    {judging.critique}
                </p>))}

            <p>Telefon til opdrætter: {dog.breeder.phone}</p>
        </Profile>
    );
}