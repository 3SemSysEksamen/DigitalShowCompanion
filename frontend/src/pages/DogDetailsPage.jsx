import { useEffect, useState } from "react"
import DogPage from "../features/DogPage.jsx"
import { dogFetch } from "../api/DogApi.js"

export default function DogDetailsPage({dog_id}){
    const [foundDog, setDog] = useState([])
    useEffect(() =>{
        dogFetch(dog_id).then(dog => setDog(dog))
    }, [dog_id])

    console.log(foundDog)
    return(
        <div className="dog-page">
            <DogPage dog = {foundDog}></DogPage>
        </div>
    )
}