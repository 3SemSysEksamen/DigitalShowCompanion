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

        case /^#\/ring\/\d+$/.test(route):
            const ringId = Number(route.split('/')[2]);
            PageComponent = <RingDetailsPage ringId={ringId} />;
            break;

        // NYT: #/dog/:id — samme mønster som ring-ruten ovenfor.
        // ÅBENT SPØRGSMÅL: Skal den gamle `#/dog` (uden id) stadig virke?
        // Hvis ikke, slet de to linjer i den efterfølgende case.
        case /^#\/showday\/\d+\/dog\/\d+$/.test(route):
            const [, , showDayId, , dogId] = route.split('/');
            console.log(showDayId)
            console.log(dogId)
            PageComponent = <DogDetailsPage showdayId={Number(showDayId)} dogId={Number(dogId)} />;
            break;

        // Beholdes så #/dog ikke falder til GroupsPage.
        // ÅBENT SPØRGSMÅL: Skal vi redirecte til #/groups i stedet, nu hvor
        // den ikke længere har et id at slå op på?
        case route === '#/dog':
            PageComponent = <DogDetailsPage dog_id={2}/>;
            break;

        case route === '#/follows':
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