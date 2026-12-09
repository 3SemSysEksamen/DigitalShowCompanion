import ShowRow from './ShowRow';

export default function ShowTable({ shows }) {
    if (shows.length === 0) {
        return <p>Der er ingen udstillinger, der passer til dit valg.</p>;
    }

    return (

        <div className="show-table__wrapper">
            <table className="show-table">
                <thead>
                <tr>
                    <th scope="col">Dato</th>
                    <th scope="col">Arrangør</th>
                    <th scope="col">Sted</th>
                    <th scope="col">Type</th>
                    <th scope="col"><span className="visually-hidden">Handling</span></th>
                </tr>
                </thead>
                <tbody>
                {shows.map(show => <ShowRow key={show.id} show={show} />)}
                </tbody>
            </table>
        </div>
    );
}