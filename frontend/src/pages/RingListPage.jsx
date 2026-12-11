
import { useEffect, useState } from "react";
import { getRingList } from "../api/RingApi";
import RingCard from "../components/cards/RingCard.jsx";
import RingFilters from "../components/RingFilters";
import {getFollowedRings, followRing, unfollowRing} from "../api/UserApi.js";
import ErrorMessage from "../components/ErrorMessage.jsx";
import CatalogueTabs from "../components/CatalogueTabs.jsx";

export default function RingListPage({ showDayId }) {
    const [rings, setRings] = useState([]);
    const [showDate, setShowDate] = useState(null);
    const [selectedLocations, setSelectedLocations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    // Fejl ved følg/stop med at følge vises over ringene i stedet for at skjule hele siden.
    const [actionError, setActionError] = useState(null);
    const [followedRings, setFollowedRings] = useState([]);




    useEffect(() => {
        async function fetchRings() {
            try {
                setLoading(true);
                setError(null);

                // 1) Ringene: skal altid virke, også for gæster
                const data = await getRingList(showDayId);

                setRings(data.rings);
                setShowDate(data.showDate);

                // 2) Fulgte ringe: kun hvis man er logget ind, og en fejl her må ikke vælte siden
                if (sessionStorage.getItem(`jwtToken`)) {
                    try {
                        setFollowedRings(await getFollowedRings());
                    } catch (err) {
                        console.error(`Kunne ikke hente fulgte ringe:`, err);
                    }
                }
            } catch (error) {
                console.error("Fejl ved hentning af ringe:", error);
                setError(error);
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
        return <ErrorMessage title="Kunne ikke hente ringene" error={error} />;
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
        setActionError(null);
        try {
            const isFollowing = followedRings.some(
                (ring) => ring.id === ringId
            );

            if (isFollowing) {
                await unfollowRing(ringId);
                setFollowedRings((previous) =>
                    previous.filter((ring) => ring.id !== ringId)
                );
            } else {
                await followRing(ringId);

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
            setActionError(error);
        }
    }


    return (
        <section className="ring-list-page">
            {/* NYT: Her indsætter vi fanerne og datoen */}
            <CatalogueTabs
                showDayId={showDayId}
                activeTab="rings"
                dateString={capitalizedDate}
            />

            <RingFilters
                locations={locations}
                selected={selectedLocations}
                onToggle={toggleLocation}
                onClear={() => setSelectedLocations([])}
            />

            <ErrorMessage
                title="Kunne ikke ændre, hvilke ringe du følger"
                error={actionError}
                onDismiss={() => setActionError(null)}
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
 