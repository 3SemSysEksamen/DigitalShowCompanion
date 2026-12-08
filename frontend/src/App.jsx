import { useEffect, useState } from 'react';
import Navbar from './components/Navbar';
import GroupsPage from './pages/GroupsPage';
import RingPage from './pages/RingPage';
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
const isStyleGuide =
    import.meta.env.DEV && window.location.pathname === '/styleguide'

// Det oprindelige indhold er flyttet ned i sin egen funktion.
// Nedenfor er vores prod.
// zero-dependency hash router
function useHashRoute() {
    const [route, setRoute] = useState(window.location.hash || '#/groups');

    useEffect(() => {
        const handleHashChange = () => setRoute(window.location.hash || '#/groups');
        window.addEventListener('hashchange', handleHashChange);
        return () => window.removeEventListener('hashchange', handleHashChange);
    }, []);

    return route;
}


function App() {
    const route = useHashRoute();

    // Styleguide vises KUN i development
    if (route === '#/styleguide' && import.meta.env.DEV) {
        return <StyleGuide />;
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

        case route === '#/ring-list':
            PageComponent = <RingListPage />;
            break;

        case /^#\/ring\/\d+$/.test(route):
            const ringId = Number(route.split('/')[2]);
            PageComponent = <RingPage ringId={ringId} />;
            break;

        case route === '#/ring':
            PageComponent = <RingPage />;
            break;

        case route === '#/dog':
            PageComponent = <DogDetailsPage dog_id={2}/>;
            break;
        case '#/follows':
            PageComponent = <FollowedDogPage />;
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

        default:
            // Fallback hvis hash er tom eller ukendt
            PageComponent = <ShowsPage />;
            break;
    }

    return (
        <>
            <Navbar />
            <main className="app-container">
                {PageComponent}
            </main>
        </>
    );
}

export default App;