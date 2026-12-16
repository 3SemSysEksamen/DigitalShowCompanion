import { useEffect, useState } from 'react';
import Navbar from './components/navBar/Navbar.jsx';
import GroupsPage from './pages/GroupsPage';
import RingDetailsPage from './pages/RingDetailsPage.jsx';
import DogDetailsPage from './pages/DogDetailsPage';
import StyleGuide from './pages/StyleGuide';
import RingListPage from './pages/RingListPage';
import BreedEntryPage from "./pages/BreedEntryPage.jsx";
import FollowedDogPage from "./pages/FollowedDogPage.jsx";
import ShowsPage from "./pages/ShowPage.jsx";
import ShowDetailsPage from "./pages/ShowDetailsPage.jsx";
import LoginPage from './pages/LoginPage';
import { ShowDayProvider } from "./context/ShowDayContext.jsx";
import ComingSoonPage from "./pages/ComingSoonPage.jsx";
import FollowedRingPage from "./pages/FollowedRingPage.jsx";
import MyPage from "./pages/MyPage.jsx";

// ------------------------------------------------------------------
// DEV: Style Guide / Kitchen Sink
// Tilgængelig på /styleguide når du kører `npm run dev`.
// Bliver IKKE med i production-builds.
// Slet ikke noget her — bare gå til http://localhost:5173/styleguide
// ------------------------------------------------------------------
// (DEAD CODE, fjernet — se note nedenfor)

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

    // ApiFetch sender 'auth:expired', når backenden afviser et gammelt token.
    // Vi nulstiller login-state, men bliver på siden.
    useEffect(() => {
        const handleExpired = () => {
            setToken(null);
            setUserName(null);
        };
        window.addEventListener('auth:expired', handleExpired);
        return () => window.removeEventListener('auth:expired', handleExpired);
    }, []);

    // Styleguide vises KUN i development
    // Vis styleguide i development
    if (route === '#/styleguide' && import.meta.env.DEV) {
        return <StyleGuide />;
    }

    if (route === '#/login') {
        return <LoginPage onLogin={handleLogin} />;
    }
    // Hvis URL'en starter med #/showday/:id, gøres id'et tilgængeligt for hele appen.
    const showDayMatch = route.match(/^#\/showday\/(\d+)/);
    const currentShowDayId = showDayMatch ? Number(showDayMatch[1]) : null;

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

        // fx #/showday/7/ring/26 (RingCard linker hertil). Dagen står i URL'en,
        // så siden virker også efter refresh eller fra et delt link.
        case /^#\/showday\/\d+\/ring\/\d+$/.test(route): {
            const [, , showDayId, , ringId] = route.split('/');
            PageComponent = <RingDetailsPage showDayId={Number(showDayId)} ringId={Number(ringId)} />;
            break;
        }



        // NYT: Global hundeprofil (View 2)
        case /^#\/dog\/\d+$/.test(route): {
            const dogId = Number(route.split('/')[2]);
            // showdayId er null her, hvilket fortæller DogDetailsPage at den skal hente historik
            PageComponent = <DogDetailsPage dogId={dogId} showdayId={null} />;
            break;
        }

        case /^#\/showday\/\d+\/dog\/\d+$/.test(route):
            const [, , showDayId, , dogId] = route.split('/');
            PageComponent = <DogDetailsPage showdayId={Number(showDayId)} dogId={Number(dogId)} />;
            break;

        case route === '#/follows':
        case /^#\/showday\/\d+\/follows$/.test(route):
            PageComponent = <FollowedDogPage />;
            break;

        case route === '#/me':
            PageComponent = <MyPage />;
            break;

        case route === '#/ring-follows':
        case /^#\/showday\/\d+\/ring-follows$/.test(route):
            PageComponent = <FollowedRingPage />;
            break;

        // fx #/showday/7/breed/420
        case /^#\/showday\/\d+\/breed\/\d+$/.test(route): {
            const [, , showDayId, , breedId] = route.split('/');
            PageComponent = <BreedEntryPage showDayId={Number(showDayId)} breedId={Number(breedId)} />;
            break;
        }

        // fx #/showday/7/groups
        case /^#\/showday\/\d+\/groups$/.test(route): {
            const showDayId = Number(route.split('/')[2]);
            PageComponent = <GroupsPage showDayId={showDayId} />;
            break;
        }

        // fx #/showday/7/rings
        case /^#\/showday\/\d+\/rings$/.test(route): {
            const showDayId = Number(route.split('/')[2]);
            PageComponent = <RingListPage showDayId={showDayId} />;
            break;
        }

        case /^#\/showday\/\d+\/info$/.test(route):
            PageComponent = <ComingSoonPage title={`Praktisk info`} />;
            break;
        case /^#\/showday\/\d+\/contact$/.test(route):
            PageComponent = <ComingSoonPage title={`Kontakt`} />;
            break;
        case /^#\/showday\/\d+\/help$/.test(route):
            PageComponent = <ComingSoonPage title={`Hjælp`} />;
            break;

        default:
            PageComponent = <ComingSoonPage title={`Siden findes ikke`} />;
            break;
    }

    return (
        <ShowDayProvider showDayId={currentShowDayId}>
            {/* Send userName og onLogout videre til Navbar */}
            <Navbar
                showDayId={currentShowDayId}
                route={route}
                userName={userName}
                onLogout={handleLogout}
            />
            <main className="app-container">
                {PageComponent}
            </main>
        </ShowDayProvider>
    );
}

export default App;
