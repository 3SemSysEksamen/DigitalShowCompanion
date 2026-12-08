import Profile from "../components/Profile.jsx"

export default function DogPage({dog}){
    //const imageBuffer = new Blob([dog.picture])
    const imageURL ="https://images.dog.ceo/breeds/beagle/n02088364_16588.jpg" //URL.createObjectURL(imageBuffer)
    const header = (dog.nickName !== null) ? dog.name + " - " + dog.nickName : dog.name
    console.log(dog.name)

    return(
            <Profile title={header}>
                <span>
                    <img alt={imageURL}></img>
                    {dog.birthDate}
                    {dog.sex}
                </span>
            </Profile>

        );
}