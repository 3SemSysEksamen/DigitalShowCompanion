import { useEffect, useState } from 'react'

function App() {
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