import { Link } from 'react-router';
import { SHOW_TYPE_LABELS } from '../../utils/showTypes';
import { formatDateRange } from '../../utils/formatDate';

export default function ShowRow({ show }) {
    return (
        <tr>
            <td className="show-table__date">{formatDateRange(show.startDate, show.endDate)}</td>
            <td>{show.organisation ?? "-"}</td>
            <td>
                <strong>{show.name}</strong>
                {show.venue && <div className="text-muted">{show.venue}</div>}
            </td>
            <td>{SHOW_TYPE_LABELS[show.showType] ?? show.showType}</td>
            <td>
                <Link to={`/show/${show.id}`} className="btn">Se udstilling</Link>
            </td>
        </tr>
    );
}