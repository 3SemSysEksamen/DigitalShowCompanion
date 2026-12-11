
import { useState } from 'react';

function LoginPage({ onLogin }) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError('');
        setLoading(true);

        try {
            const credentials = btoa(`${username}:${password}`);

            // Relativ sti: går gennem Vite-proxyen i dev og nginx i Docker/prod.
            const response = await fetch(
                '/api/auth/login',
                {
                    method: 'POST',
                    headers: {
                        'Authorization': `Basic ${credentials}`
                    }
                }
            );

            if (!response.ok) {
                throw new Error('Forkert email eller adgangskode');
            }

            const token = response.headers.get('Authorization');

            if (!token) {
                throw new Error('Serveren returnerede ikke et JWT-token');
            }

            onLogin(token);

        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">
            <h1>DKK Show Companion</h1>

            <form onSubmit={handleSubmit}>
                <input
                    type="email"
                    placeholder="Email"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    required
                />

                <input
                    type="password"
                    placeholder="Adgangskode"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                />

                <button type="submit" disabled={loading}>
                    {loading ? 'Logger ind...' : 'Log ind'}
                </button>
            </form>

            {error && <p>{error}</p>}
        </div>
    );
}

export default LoginPage;
