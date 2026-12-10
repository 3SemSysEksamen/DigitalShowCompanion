import { useEffect, useState } from "react"
import { dog as getDog } from "../api/DogApi.js"
import DogPage from "../features/DogPage.jsx"
import ErrorMessage from "../components/ErrorMessage.jsx"

// NYT: modtager dogId fra App.jsx routing.
export default function DogDetailsPage({ showdayId, dogId }) {
    // ÆNDRET: start som `null` i stedet for `[]` —
    // DogPage forventer et objekt, ikke en liste.
    const [foundDog, setDog] = useState(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState(null)

    useEffect(() => {
        // NYT: hvis der ikke er noget id, er der intet at hente.
        if (!dogId) return

        // NYT: samme `ignore`-mønster som RingDetailsPage bruger,
        // så vi ikke setState'er hvis man navigerer væk midt i fetch.
        let ignore = false

        async function fetchDog() {
            try {
                setLoading(true)
                setError(null)
                const data = await getDog(showdayId, dogId)
                if (!ignore) setDog(data)
            } catch (err) {
                console.error("Fejl ved hentning af hund:", err)
                if (!ignore) setError(err)
            } finally {
                if (!ignore) setLoading(false)
            }
        }

        fetchDog()
        return () => { ignore = true }
    }, [showdayId, dogId])

    // NYT: simpel guard så vi ikke renderer DogPage med null-data.
    if (!dogId) return <p>Ingen hund valgt.</p>
    if (loading) return <p>Henter hund...</p>
    if (error) return <ErrorMessage title="Kunne ikke hente hunden" error={error} />
    if (!foundDog) return null

    return (
        <div className="dog-page">
            <DogPage dog={foundDog} />
        </div>
    )
}