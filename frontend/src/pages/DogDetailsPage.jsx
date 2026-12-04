import { useEffect, useState } from "react"
import DogPage from "../features/DogPage.jsx"
import { dogFetch } from "../api/DogApi.js"

export default function DogDetailsPage({dog_id}){
    const [foundDog, setDog] = useState([])
    useEffect(() =>{
        setDog(dogFetch(dog_id))
    }, [])

    return(
        <div className="dog-page">
            <DogPage dog = {foundDog}></DogPage>
        </div>
    )
}