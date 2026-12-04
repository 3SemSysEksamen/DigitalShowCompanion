
import { useState } from "react";
import { mockRingList, mockShowDate } from "../mocks/mockRingList";
import RingCard from "../components/RingCard";

export default function RingListPage() {
    const [selectedLocations, setSelectedLocations] = useState([]);

    const showDate = new Date(mockShowDate + "T12:00:00");

    const formattedDate = new Intl.DateTimeFormat("da-DK", {
        weekday: "long",
        day: "numeric",
        month: "long",
        year: "numeric"
    }).format(showDate);

    const capitalizedDate =
        formattedDate.charAt(0).toUpperCase() + formattedDate.slice(1);

    // Find all unique locations
    const locations = [...new Set(
        mockRingList.map((ring) => ring.location)
    )];

    // Add or remove location from filter
    function toggleLocation(location) {
        if (selectedLocations.includes(location)) {
            setSelectedLocations(
                selectedLocations.filter((selected) => selected !== location)
            );
        } else {
            setSelectedLocations([...selectedLocations, location]);
        }
    }

    // Filter rings by chosen locations
    const filteredRings = mockRingList.filter((ring) => {
        return selectedLocations.length === 0 ||
            selectedLocations.includes(ring.location);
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
                    Ryd filter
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
                    <RingCard key={ring.ringId} ring={ring} />
                ))}
            </div>
        </section>
    );
}
