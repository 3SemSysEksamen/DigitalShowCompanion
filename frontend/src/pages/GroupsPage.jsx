import { useEffect, useState } from 'react';
import GroupAccordion from '../features/GroupAccordion';
import { getGroups } from '../api/RingApi';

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
                setError("Kunne ikke hente kataloget fra serveren.");
            } finally {
                setLoading(false);
            }
        }
        fetchGroups();
    }, [showDayId]);

    if (loading) return <p>Henter katalog...</p>;
    if (error) return <p>{error}</p>;

    return (
        <section className="groups-page">
            <h1 style={{ marginBottom: '20px' }}>Katalog - Grupper</h1>
            {groups.map((group, i) => (
                <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
            ))}
        </section>
    );
}