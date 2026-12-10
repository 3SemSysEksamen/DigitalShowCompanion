import { useEffect, useState } from 'react';
import GroupAccordion from '../features/GroupAccordion';
import { getGroups } from '../api/RingApi';
import ErrorMessage from '../components/ErrorMessage.jsx';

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
    if (error) return <ErrorMessage title="Kunne ikke hente kataloget" error={error} />;

    if (groups.length === 0) {
        return (
            <section className="groups-page">
                <h1>Katalog - Grupper</h1>
                <p>Kataloget for denne dag er ikke offentliggjort endnu. Det offentliggøres på udstillingsdagen.</p>
                <a href="#/shows">Tilbage til udstillinger</a>
            </section>
        );
    }

    return (
        <section className="groups-page">
            <h1 style={{ marginBottom: '20px' }}>Katalog - Grupper</h1>
            {groups.map((group, i) => (
                <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
            ))}
        </section>
    );
}