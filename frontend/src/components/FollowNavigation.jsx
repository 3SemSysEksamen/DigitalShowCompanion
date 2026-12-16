import { useNavigate } from 'react-router';
import { useShowDayId } from "../context/ShowDayContext.jsx";

export default function FollowNavigation({ active }) {
    const showDayId = useShowDayId();
    const navigate = useNavigate();

    const dogsPath = showDayId
        ? `/showday/${showDayId}/follows`
        : "/follows";

    const ringsPath = showDayId
        ? `/showday/${showDayId}/ring-follows`
        : "/ring-follows";

    return (
        <div className="tabs" role="group" aria-label="Følge-navigation">
            <button
                type="button"
                className={`tabs__tab ${active === "dogs" ? "tabs__tab--active" : ""}`}
                aria-current={active === "dogs" ? "page" : undefined}
                onClick={() => {
                    navigate(dogsPath);
                }}
            >
                Hunde jeg følger
            </button>

            <button
                type="button"
                className="tabs__tab"
                disabled
            >
                Mine hunde
            </button>

            <button
                type="button"
                className={`tabs__tab ${active === "rings" ? "tabs__tab--active" : ""}`}
                aria-current={active === "rings" ? "page" : undefined}
                onClick={() => {
                    navigate(ringsPath);
                }}
            >
                Ringe jeg følger
            </button>
        </div>
    );
}
