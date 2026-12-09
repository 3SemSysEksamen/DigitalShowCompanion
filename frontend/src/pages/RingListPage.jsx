
import { useEffect, useState } from "react";
import {getRingList} from "../api/RingApi";
import RingCard from "../components/RingCard";
import {getFollowedRings, followRing, unfollowRing} from "../api/UserApi.js";
import { CURRENT_USER_ID } from "../utils/currentUser.js";


export default function RingListPage() {
    const [rings, setRings] = useState([]);
    const [showDate, setShowDate] = useState(null);
    const [selectedLocations, setSelectedLocations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [followedRings, setFollowedRings] = useState([]);

    const showDayId = 7;

    useEffect(() => {
        async function fetchRings() {
            try {
                setLoading(true);
                setError(null);

                const [data, followedData] = await Promise.all([
                    getRingList(showDayId),
                    getFollowedRings(CURRENT_USER_ID)
                ]);

                setRings(data.rings);
                setShowDate(data.showDate);
                setFollowedRings(followedData);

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

    // Find all unique locations
    const locations = [...new Set(
        rings.map((ring) => ring.location.ringLocationName)
    )];

    // add or remove location form filter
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

    // filter rings by chosen locatons
    const filteredRings = rings.filter((ring) => {
        return selectedLocations.length === 0 ||
            selectedLocations.includes(ring.location.ringLocationName);
    });

    async function toggleFollow(ringId) {
        try {
            const isFollowing = followedRings.some(
                (ring) => ring.id === ringId
            );

            if (isFollowing) {
                await unfollowRing(CURRENT_USER_ID, ringId);
                setFollowedRings((previous) =>
                    previous.filter((ring) => ring.id !== ringId)
                );
            } else {
                await followRing(CURRENT_USER_ID, ringId);

                const ring = rings.find((ring) => ring.ringId === ringId);

                setFollowedRings((previous) => [
                    ...previous,
                    {
                        id: ring.ringId,
                        ringName: ring.ringName,
                        date: showDate
                    }
                ]);
            }
        } catch (error) {
            console.error("Fejl ved ændring af ring-følge:", error);
            setError("Kunne ikke ændre følge-status.");
        }
    }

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
                    <RingCard
                        key={ring.ringId}
                        ring={ring}
                        isFollowing={followedRings.some(
                            (followedRing) => followedRing.id === ring.ringId
                        )}
                        onToggleFollow={toggleFollow}
                    />
                ))}
            </div>
        </section>
    );
}
