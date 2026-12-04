import { useEffect, useState } from "react"
import DogPage from "../features/DogPage.jsx"
import { getDogDetails } from "../api/DogApi.js"

export default function DogDetailsPage(dog_id){
    const [foundDog, setDog] = useState([])

    useEffect(() =>{
        setDog(getDogDetails(dog_id))
    }, [])

    return(
        <div className="dog-page">
            <DogPage dog = {foundDog}></DogPage>
        </div>
    )
}