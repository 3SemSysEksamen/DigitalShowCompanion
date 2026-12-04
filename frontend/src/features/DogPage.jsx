import Profile from "../components/Profile.jsx"

export default function DogPage({dog, defaultOpen = false}){
    const imageBuffer = new Blob([dog.picture])
    const imageURL = URL.createObjectURL(imageBuffer)
    const header = dog.name + " - " + dog.nickName

    return(
            <Profile title={header}>
                <span>
                    <img alt={imageURL}></img>
                    dog.birthDate
                    dog.sex
                </span>
            </Profile>

        );
}