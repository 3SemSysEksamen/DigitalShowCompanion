
import { useEffect, useState } from "react";
import { getRingList } from "../api/RingApi";
import RingCard from "../components/cards/RingCard.jsx";
import RingFilters from "../components/RingFilters";
import {getFollowedRings, followRing, unfollowRing} from "../api/UserApi.js";
import { CURRENT_USER_ID } from "../utils/currentUser.js";


export default function RingListPage({ showDayId }) {
    const [rings, setRings] = useState([]);
    const [showDate, setShowDate] = useState(null);
    const [selectedLocations, setSelectedLocations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [followedRings, setFollowedRings] = useState([]);




    useEffect(() => {
        async function fetchRings() {
            try {
                setLoading(true);
                setError(null);

                // 1) Ringene: skal altid virke, også for gæster
                const data = await getRingList(showDayId);
>>>>>>> theirs

                setRings(data.rings);
                setShowDate(data.showDate);

                // 2) Fulgte ringe: kun hvis man er logget ind, og en fejl her må ikke vælte siden
                if (sessionStorage.getItem(`jwtToken`)) {
                    try {
                        setFollowedRings(await getFollowedRings(CURRENT_USER_ID));
                    } catch (err) {
                        console.error(`Kunne ikke hente fulgte ringe:`, err);
                    }
                }
            } catch (error) {
                console.error("Fejl ved hentning af ringe:", error);
                setError("Kunne ikke hente ringene fra serveren.");
            } finally {
                setLoading(false);
            }
        }

        fetchRings();
    }, [showDayId]);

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

    // Find all unique locations
    // Find alle unikke lokationer
    // RETTET - til DTO navnet, se: RingLocationDTO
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
    // NYT: filter er rykket i sit eget component.
    // Tomt filter = vis alt (matcher RingFilters' "Ryd filtre"-knap).
    const filteredRings = selectedLocations.length === 0
        ? rings
        : rings.filter((ring) =>
            selectedLocations.includes(ring.location.ringLocationName)
        );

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

                const ring = rings.find((r) => r.ringId === ringId);
                if (!ring) return; // Safeguard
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
