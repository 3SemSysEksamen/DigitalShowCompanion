import { Link } from 'react-router';
import { useEffect, useState } from 'react';
import GroupAccordion from '../features/GroupAccordion';
import { getGroups } from '../api/RingApi';
import ErrorMessage from '../components/ErrorMessage.jsx';
import CatalogueTabs from "../components/CatalogueTabs.jsx";


// Backenden sender denne kode (CatalogueNotFoundException), når dagen findes,
// men ringene ikke er offentliggjort endnu. Det er ikke en fejl for brugeren.
const CATALOGUE_NOT_PUBLISHED = 'CATALOGUE_NOT_PUBLISHED';

export default function GroupsPage({ showDayId }) {
    const [groups, setGroups] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        async function fetchGroups() {
            try {
                setLoading(true);
                setError(null);
                const data = await getGroups(showDayId);
                setGroups(data);
            } catch (err) {
                console.error("Fejl ved hentning af grupper:", err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        fetchGroups();
    }, [showDayId]);

    if (loading) return <p>Henter katalog...</p>;

    if (error?.code === CATALOGUE_NOT_PUBLISHED || (!error && groups.length === 0)) {
        return (
            <section className="groups-page">
                <CatalogueTabs showDayId={showDayId} activeTab="groups" /> {/* <-- NYT */}
                <h1>Katalog - Grupper</h1>
                <p>Kataloget for denne dag er ikke offentliggjort endnu. Det offentliggøres på udstillingsdagen.</p>
                <Link to="/shows">Tilbage til udstillinger</Link>
            </section>
        );
    }

    if (error) return <ErrorMessage title="Kunne ikke hente kataloget" error={error} />;

    return (
        <section className="groups-page">
            <CatalogueTabs showDayId={showDayId} activeTab="groups" /> {/* <-- NYT */}
            <h1 style={{ marginBottom: '20px' }}>Katalog - Grupper</h1>
            {groups.map((group, i) => (
                <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
            ))}
        </section>
    );
}