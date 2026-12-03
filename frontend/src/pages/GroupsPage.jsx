import { useEffect, useState } from 'react';
import GroupAccordion from '../features/GroupAccordion';
import { groupsMock } from '../mocks/groupsMock';

export default function GroupsPage() {
    const [groups, setGroups] = useState([]);

    useEffect(() => {
        // TODO: fake for nu. Skal bruge Api fetch senere
        setGroups(groupsMock);
    }, []);

    return (
        <div className="groups-page">
            {groups.map((group, i) => (
                <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
            ))}
        </div>
    );
}