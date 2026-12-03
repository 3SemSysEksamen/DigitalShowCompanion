import { useEffect, useState } from "react"
import DogPage from "../features/DogPage.jsx"

export default function DogDetailsPage(){
    const [foundDog, setDog] = useState([])
    useEffect(() =>{

    }, [])

    return(
        <div className="dog-page">
            <DogPage dog = {foundDog}></DogPage>
        </div>
    )
}