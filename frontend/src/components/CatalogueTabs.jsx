import { Link } from 'react-router';
import { formatLongDate } from '../utils/formatDate'; // Antager du har denne, ellers brug din nuværende dato-formatering

export default function CatalogueTabs({ showDayId, activeTab, dateString }) {
    return (
        <div className="catalogue-toolbar">
            <div className="tabs">
                <Link
                    to={`/showday/${showDayId}/groups`}
                    className={`tabs__tab ${activeTab === 'groups' ? 'tabs__tab--active' : ''}`}
                >
                    Grupper
                </Link>
                <Link
                    to={`/showday/${showDayId}/rings`}
                    className={`tabs__tab ${activeTab === 'rings' ? 'tabs__tab--active' : ''}`}
                >
                    Ringe
                </Link>
            </div>

            {dateString && (
                <div className="catalogue-toolbar__date">
                    {dateString}
                </div>
            )}
        </div>
    );
}