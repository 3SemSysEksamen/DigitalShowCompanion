import { useEffect, useState } from 'react';
import { Route, Routes, useLocation, useNavigate, useParams } from 'react-router';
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
import { parseNumericParams, showDayIdFromPath } from "./utils/routeParams.js";

// ------------------------------------------------------------------
// DEV: Style Guide / Kitchen Sink
// Tilgængelig på /styleguide når du kører `npm run dev`.
// Bliver IKKE med i production-builds.
// Slet ikke noget her — bare gå til http://localhost:5173/styleguide
// ------------------------------------------------------------------
// (DEAD CODE, fjernet — se note nedenfor)

// Vises for ukendte ruter og for ruter med et id, der ikke er et tal.
const NOT_FOUND = <ComingSoonPage title={`Siden findes ikke`} />;

// Læser id'erne fra URL'en (useParams) og giver dem videre som tal.
function WithNumericParams({ render }) {
    const params = parseNumericParams(useParams());
    return params ? render(params) : NOT_FOUND;
}


function App() {
    const route = useLocation().pathname;
    const navigate = useNavigate();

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

        navigate('/shows');
    };

    const handleLogout = () => {
        sessionStorage.removeItem('jwtToken');
        setToken(null);
        setUserName(null);
        navigate('/shows');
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
    if (route === '/styleguide' && import.meta.env.DEV) {
        return <StyleGuide />;
    }

    if (route === '/login') {
        return <LoginPage onLogin={handleLogin} />;
    }
    // Hvis URL'en starter med /showday/:id, gøres id'et tilgængeligt for hele appen.
    const currentShowDayId = showDayIdFromPath(route);

    // Rutetabel. Id'er i URL'en skal være tal, ellers vises "Siden findes ikke".
    const PageComponent = (
        <Routes>
            {/* Forsiden er udstillingslisten */}
            <Route path="/" element={<ShowsPage />} />
            <Route path="/shows" element={<ShowsPage />} />

            <Route path="/show/:showId" element={
                <WithNumericParams render={({ showId }) => <ShowDetailsPage showId={showId} />} />
            } />

            {/* fx /showday/7/ring/26 (RingCard linker hertil). Dagen står i URL'en,
                så siden virker også efter refresh eller fra et delt link. */}
            <Route path="/showday/:showDayId/ring/:ringId" element={
                <WithNumericParams render={({ showDayId, ringId }) =>
                    <RingDetailsPage showDayId={showDayId} ringId={ringId} />} />
            } />

            {/* Global hundeprofil (View 2): showdayId er null, så DogDetailsPage henter historik */}
            <Route path="/dog/:dogId" element={
                <WithNumericParams render={({ dogId }) => <DogDetailsPage dogId={dogId} showdayId={null} />} />
            } />

            <Route path="/showday/:showDayId/dog/:dogId" element={
                <WithNumericParams render={({ showDayId, dogId }) =>
                    <DogDetailsPage showdayId={showDayId} dogId={dogId} />} />
            } />

            <Route path="/follows" element={<FollowedDogPage />} />
            <Route path="/showday/:showDayId/follows" element={
                <WithNumericParams render={() => <FollowedDogPage />} />
            } />

            <Route path="/ring-follows" element={<FollowedRingPage />} />
            <Route path="/showday/:showDayId/ring-follows" element={
                <WithNumericParams render={() => <FollowedRingPage />} />
            } />

            {/* fx /showday/7/breed/420 */}
            <Route path="/showday/:showDayId/breed/:breedId" element={
                <WithNumericParams render={({ showDayId, breedId }) =>
                    <BreedEntryPage showDayId={showDayId} breedId={breedId} />} />
            } />

            {/* fx /showday/7/groups */}
            <Route path="/showday/:showDayId/groups" element={
                <WithNumericParams render={({ showDayId }) => <GroupsPage showDayId={showDayId} />} />
            } />

            {/* fx /showday/7/rings */}
            <Route path="/showday/:showDayId/rings" element={
                <WithNumericParams render={({ showDayId }) => <RingListPage showDayId={showDayId} />} />
            } />

            <Route path="/showday/:showDayId/info" element={
                <WithNumericParams render={() => <ComingSoonPage title={`Praktisk info`} />} />
            } />
            <Route path="/showday/:showDayId/contact" element={
                <WithNumericParams render={() => <ComingSoonPage title={`Kontakt`} />} />
            } />
            <Route path="/showday/:showDayId/help" element={
                <WithNumericParams render={() => <ComingSoonPage title={`Hjælp`} />} />
            } />

            <Route path="*" element={NOT_FOUND} />
        </Routes>
    );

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
