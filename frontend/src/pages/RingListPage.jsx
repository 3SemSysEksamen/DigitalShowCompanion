import { useEffect, useState } from "react";
import { getRingList } from "../api/RingApi";
import RingCard from "../components/RingCard";
import RingFilters from "../components/RingFilters";

export default function RingListPage() {
    const [rings, setRings] = useState([]);
    const [showDate, setShowDate] = useState(null);
    const [selectedLocations, setSelectedLocations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const showDayId = 7;

    useEffect(() => {
        async function fetchRings() {
            try {
                setLoading(true);
                setError(null);

                const data = await getRingList(showDayId);
                // NYT: forsvarende læsning — hvis backend en dag sender en
                // liste af nulls i stedet for { rings, showDate }, så crasher
                // vi ikke.
                // OBS Johan: er RingListDTO faktisk { rings, showDate }?
                // Bekræft mod RingListDTO.java og fjern fallback. tjek evt postman
                setRings(Array.isArray(data) ? data : (data.rings ?? []));
                setShowDate(Array.isArray(data) ? null : (data.showDate ?? null));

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

    // NYT: guard mod null — new Date("nullT12:00:00") giver Invalid Date,
    // og Intl.DateTimeFormat.format() kaster på det i nogle browsere.
    let capitalizedDate = null;
    if (showDate) {
        const date = new Date(showDate + "T12:00:00");
        if (!Number.isNaN(date.getTime())) {
            const formattedDate = new Intl.DateTimeFormat("da-DK", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            }).format(date);
            capitalizedDate =
                formattedDate.charAt(0).toUpperCase() + formattedDate.slice(1);
        }
    }

    // Find alle unikke lokationer
    // RETTET - til DTO navnet, se: RingLocationDTO
    const locations = [...new Set(
        rings.map((ring) => ring.location.ringLocationName)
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

    // NYT: filter er rykket i sit eget component.
    // Tomt filter = vis alt (matcher RingFilters' "Ryd filtre"-knap).
    const filteredRings = selectedLocations.length === 0
        ? rings
        : rings.filter((ring) =>
            selectedLocations.includes(ring.location.ringLocationName)
        );

    return (
        <section className="ring-list-page">
            <h1>Ringe</h1>
            {capitalizedDate && (
                <p className="ring-list__date">{capitalizedDate}</p>
            )}

            <RingFilters
                locations={locations}
                selected={selectedLocations}
                onToggle={toggleLocation}
                onClear={() => setSelectedLocations([])}
            />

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