import { useEffect, useState } from 'react';
import GroupAccordion from '../features/GroupAccordion';
import { groupsMock } from '../mocks/groupsMock';

export default function GroupsPage() {
    const [groups, setGroups] = useState([]);

    useEffect(() => {
        setGroups(groupsMock);
    }, []);

    return (
        // Vi bruger en <section> i stedet for div for semantik
        <section className="groups-page">
            <h1 style={{ marginBottom: '20px' }}>Katalog - Grupper</h1>

            {groups.map((group, i) => (
                <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
            ))}
        </section>
    );
}