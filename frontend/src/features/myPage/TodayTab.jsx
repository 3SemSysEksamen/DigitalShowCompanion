import { useEffect, useState } from "react";
import { getToday } from "../../api/UserApi.js";
import Badge from "../../components/Badge.jsx";
import ErrorMessage from "../../components/ErrorMessage.jsx";
import { queueText } from "../../utils/todayStatus.js";

const REFRESH_INTERVAL = 60000; // = 1 min., som på følg-siderne

// "Min side" → "I dag": status for de fulgte hunde, der udstilles i dag (#165).
export default function TodayTab() {
    const [dogs, setDogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        async function loadToday() {
            try {
                setDogs(await getToday());
                setError(null);
            } catch (err) {
                console.error(err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        loadToday();

        // hent igen hvert minut, så "hunde foran" og ventetid følger ringen
        const intervalId = setInterval(loadToday, REFRESH_INTERVAL);
        return () => clearInterval(intervalId);
    }, []);

    if (loading) return <p>Henter dagens overblik...</p>;
    if (error) return <ErrorMessage title="Kunne ikke hente dagens overblik" error={error} />;
    if (dogs.length === 0) {
        return <p>Ingen af de hunde, du følger, skal udstilles i dag. God fridag!</p>;
    }

    return (
        <ul className="today-list">
            {dogs.map((dog) => (
                <TodayCard key={`${dog.dogId}-${dog.showDayId}`} dog={dog} />
            ))}
        </ul>
    );
}

function TodayCard({ dog }) {
    const dogLink = `#/showday/${dog.showDayId}/dog/${dog.dogId}`;
    const ringLink = dog.ringId ? `#/showday/${dog.showDayId}/ring/${dog.ringId}` : null;

    return (
        <li className={`today-card ${dog.judged ? "today-card--judged" : ""}`.trim()}>
            <header className="today-card__header">
                <a href={dogLink} className="today-card__name">{dog.dogName}</a>
                <span className="text-muted">{dog.breed}</span>
            </header>

            <p className="today-card__place">
                {ringLink ? <a href={ringLink}>{dog.ringName}</a> : "Ingen ring endnu"}
                {dog.catalogueNumber != null && <> · Kat.nr. {dog.catalogueNumber}</>}
                <span className="text-muted"> · {dog.showName}</span>
            </p>

            {dog.judged ? <TodayResult result={dog.result} /> : (
                <>
                    <p className="today-card__queue">{queueText(dog)}</p>
                    {dog.dogsAhead > 0 && dog.currentCatalogueNumber != null && (
                        <p className="text-muted">
                            Bedømmes nu: kat.nr. {dog.currentCatalogueNumber} {dog.currentDogName}
                        </p>
                    )}
                </>
            )}
        </li>
    );
}

function TodayResult({ result }) {
    if (!result) return null;
    return (
        <div className="today-card__result">
            <span>Bedømt:</span>
            {result.grade && <Badge type={result.grade} />}
            {result.classPlacement != null && <span>Nr. {result.classPlacement} i klassen</span>}
            {result.hasCk && <Badge type="CK" />}
            {result.awards.map((award) => <Badge key={award} type={award} />)}
        </div>
    );
}
