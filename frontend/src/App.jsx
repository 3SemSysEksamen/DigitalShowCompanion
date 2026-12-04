import { useEffect, useState } from 'react'
import StyleGuide from './pages/StyleGuide'

// ------------------------------------------------------------------
// DEV: Style Guide / Kitchen Sink
// Tilgængelig på /styleguide når du kører `npm run dev`.
// Bliver IKKE med i production-builds.
// Slet ikke noget her — bare gå til http://localhost:5173/styleguide
// ------------------------------------------------------------------
const isStyleGuide =
    import.meta.env.DEV && window.location.pathname === '/styleguide'

function App() {
    // Early return: hvis vi er på /styleguide, vis KUN styleguiden.
    if (isStyleGuide) {
        return <StyleGuide />
    }

    // ... ellers: det oprindelige indhold, urørt
    return <HelloWorldCheck />
}

// Det oprindelige indhold er flyttet ned i sin egen funktion.
// Nedenfor er vores prod.
function HelloWorldCheck() {
    const [message, setMessage] = useState('Henter...')

    useEffect(() => {
        fetch('/api/hello-world')
            .then((res) => {
                if (!res.ok) throw new Error(`HTTP ${res.status}`)
                return res.text()
            })
            .then(setMessage)
            .catch((err) => setMessage(`Fejl: ${err.message}`))
    }, [])

    return (
        <main>
            <h1>Digital Show Companion</h1>
            <p>{message}</p>
        </main>
    )
}

export default App