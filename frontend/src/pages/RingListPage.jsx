
import { useEffect, useState } from "react";
import { getRingView } from "../api/RingApi";
import RingCard from "../components/RingCard";

export default function RingListPage() {
    const [rings, setRings] = useState([]);
    const [showDate, setShowDate] = useState(null);
    const [selectedLocations, setSelectedLocations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const showDayId = 13;

    useEffect(() => {
        async function fetchRings() {
            try {
                setLoading(true);
                setError(null);

                const data = await getRingView(showDayId);
                setRings(data.rings);
                setShowDate(data.showDate);

            } catch (error) {
                console.error("Fejl ved hentning af ringe:", error);
                setError("Kunne ikke hente ringene fra serveren.");
            } finally {
                setLoading(false);
            }
        }

        fetchRings();
    }, []);

    if (loading) {
        return <p>Henter ringoversigt...</p>;
    }

    if (error) {
        return <p>{error}</p>;
    }

    const date = new Date(showDate + "T12:00:00");


    const formattedDate = new Intl.DateTimeFormat("da-DK", {
        weekday: "long",
        day: "numeric",
        month: "long",
        year: "numeric"
    }).format(date);

    const capitalizedDate =
        formattedDate.charAt(0).toUpperCase() + formattedDate.slice(1);

    // Find alle unikke lokationer
    const locations = [...new Set(
        rings.map((ring) => ring.location.name)
    )];

    // Tilføj eller fjern en lokation fra filteret
    function toggleLocation(location) {
        if (selectedLocations.includes(location)) {
            setSelectedLocations(
                selectedLocations.filter(
                    (selected) => selected !== location
                )
            );
        } else {
            setSelectedLocations([...selectedLocations, location]);
        }
    }

    // Filtrer ringene efter valgte lokationer
    const filteredRings = rings.filter((ring) => {
        return selectedLocations.length === 0 ||
            selectedLocations.includes(ring.location.name);
    });

    return (
        <section>
            <h1>Ringoversigt</h1>

            <p className="ring-list__date">
                {capitalizedDate}
            </p>

            <div className="ring-filters">
                <button
                    type="button"
                    className="ring-filters__button ring-filters__clear"
                    onClick={() => setSelectedLocations([])}
                >
                    Ryd filtre
                </button>

                {locations.map((location) => (
                    <button
                        key={location}
                        type="button"
                        className={`ring-filters__button ${
                            selectedLocations.includes(location)
                                ? "ring-filters__button--active"
                                : ""
                        }`}
                        onClick={() => toggleLocation(location)}
                    >
                        {location}
                    </button>
                ))}
            </div>

            <div className="ring-grid">
                {filteredRings.map((ring) => (
                    <RingCard
                        key={ring.ringId}
                        ring={ring}
                    />
                ))}
            </div>
        </section>
    );
}
