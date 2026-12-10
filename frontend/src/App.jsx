
import { useEffect, useState } from 'react';
import Navbar from './components/Navbar';
import GroupsPage from './pages/GroupsPage';
import RingDetailsPage from './pages/RingDetailsPage.jsx';
import DogDetailsPage from './pages/DogDetailsPage';
import StyleGuide from './pages/StyleGuide';
import RingListPage from './pages/RingListPage';
import BreedEntryPage from "./pages/BreedEntryPage.jsx";
import FollowedDogPage from "./pages/FollowedDogPage.jsx";
import ShowsPage from "./pages/ShowPage.jsx";
import ShowDetailsPage from "./pages/ShowDetailsPage.jsx";

// ------------------------------------------------------------------
// DEV: Style Guide / Kitchen Sink
// Tilgængelig på /styleguide når du kører `npm run dev`.
// Bliver IKKE med i production-builds.
// Slet ikke noget her — bare gå til http://localhost:5173/styleguide
// ------------------------------------------------------------------
// (DEAD CODE, fjernet — se note nedenfor)
import LoginPage from './pages/LoginPage';

// zero-dependency hash router
function useHashRoute() {
    const [route, setRoute] = useState(window.location.hash || '#/shows');

    useEffect(() => {
        const handleHashChange = () => setRoute(window.location.hash || '#/shows');
        window.addEventListener('hashchange', handleHashChange);
        return () => window.removeEventListener('hashchange', handleHashChange);
    }, []);

    return route;
}

function App() {
    const route = useHashRoute();

    const [token, setToken] = useState(
        sessionStorage.getItem('jwtToken')
    );

    const getUserNameFromToken = (jwtToken) => {
        if (!jwtToken) return null;

        try {
            const payload = JSON.parse(atob(jwtToken.split('.')[1]));
            return payload.app_user_name;
        } catch {
            return null;
        }
    };

    const [userName, setUserName] = useState(
        getUserNameFromToken(sessionStorage.getItem('jwtToken'))
    );

    const handleLogin = (jwtToken) => {
        sessionStorage.setItem('jwtToken', jwtToken);
        setToken(jwtToken);
        setUserName(getUserNameFromToken(jwtToken));

        window.location.hash = '#/shows';
    };

    const handleLogout = () => {
        sessionStorage.removeItem('jwtToken');
        setToken(null);
        setUserName(null);
        window.location.hash = '#/shows';
    };

    // Vis styleguide i development
    if (route === '#/styleguide' && import.meta.env.DEV) {
        return <StyleGuide />;
    }

    if (route === '#/login') {
        return <LoginPage onLogin={handleLogin} />;
    }

    // Router logic
    let PageComponent;

    switch (true) {
        case route === '#/shows':
            PageComponent = <ShowsPage />;
            break;

        case /^#\/show\/\d+$/.test(route): {
            const showId = Number(route.split('/')[2]);
            PageComponent = <ShowDetailsPage showId={showId} />;
            break;
        }

        case /^#\/ring\/\d+$/.test(route): {
            const ringId = Number(route.split('/')[2]);
            PageComponent = <RingDetailsPage ringId={ringId} />;
            break;
        }

        case /^#\/showday\/\d+\/dog\/\d+$/.test(route): {
            const [, , showDayId, , dogId] = route.split('/');
            PageComponent = <DogDetailsPage showdayId={Number(showDayId)} dogId={Number(dogId)} />;
            break;
        }

        case route === '#/dog':
            PageComponent = <DogDetailsPage dog_id={2} />;
            break;

        case route === '#/follows':
            PageComponent = <FollowedDogPage />;
            break;

        case /^#\/showday\/\d+\/breed\/\d+$/.test(route): {
            const [, , showDayId, , breedId] = route.split('/');
            PageComponent = <BreedEntryPage showDayId={Number(showDayId)} breedId={Number(breedId)} />;
            break;
        }

        case /^#\/showday\/\d+\/groups$/.test(route): {
            const showDayId = Number(route.split('/')[2]);
            PageComponent = <GroupsPage showDayId={showDayId} />;
            break;
        }

        case /^#\/showday\/\d+\/rings$/.test(route): {
            const showDayId = Number(route.split('/')[2]);
            PageComponent = <RingListPage showDayId={showDayId} />;
            break;
        }

        default:
            PageComponent = <ShowsPage />;
            break;
    }

    return (
        <>
            <Navbar userName={userName} onLogout={handleLogout} />
            <main className="app-container">
                {PageComponent}
            </main>
        </>
    );
}

export default App;
