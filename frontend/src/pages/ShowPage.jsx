import { useEffect, useState } from 'react';
import ShowTable from '../features/shows/ShowTable.jsx';
import Pagination from '../components/Pagination';
import { getShows } from '../api/ShowApi';
import { SHOW_TYPE_LABELS } from '../utils/showTypes';
import ErrorMessage from '../components/ErrorMessage.jsx';

const PAGE_SIZE = 15;

export default function ShowsPage() {
    const [shows, setShows] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [selectedType, setSelectedType] = useState("ALL");
    const [activeTab, setActiveTab] = useState("upcoming"); // "upcoming" eller "past"
    const [page, setPage] = useState(1);

    useEffect(() => {
        async function fetchShows() {
            try {
                const data = await getShows();
                setShows(data);
            } catch (err) {
                console.error("Fejl ved hentning af udstillinger:", err);
                setError(err);
            } finally {
                setLoading(false);
            }
        }
        fetchShows();
    }, []);

    function changeTab(tab) {
        setActiveTab(tab);
        setPage(1);
    }

    function changeType(type) {
        setSelectedType(type);
        setPage(1);
    }

    if (loading) return <p>Henter udstillinger...</p>;
    if (error) return <ErrorMessage title="Kunne ikke hente udstillingerne" error={error} />;

    const today = new Date().toISOString().slice(0, 10);

    // 1. Vælg fane
    const tabShows = activeTab === "upcoming"
        ? shows.filter(show => show.endDate >= today)
        : shows.filter(show => show.endDate < today).reverse(); // nyeste først

    // 2. Filtrér på type
    const filteredShows = tabShows.filter(show =>
        selectedType === "ALL" || show.showType === selectedType);

    // 3. Klip den aktuelle side ud
    const totalPages = Math.ceil(filteredShows.length / PAGE_SIZE);
    const visibleShows = filteredShows.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

    return (
        <section className="shows-page">
            <h1>Udstillinger</h1>

            <div className="shows-page__toolbar">
                <div className="tabs">
                    <button className={activeTab === "upcoming" ? "tabs__tab tabs__tab--active" : "tabs__tab"}
                            aria-pressed={activeTab === "upcoming"}
                            onClick={() => changeTab("upcoming")}>Kommende</button>
                    <button className={activeTab === "past" ? "tabs__tab tabs__tab--active" : "tabs__tab"}
                            aria-pressed={activeTab === "past"}
                            onClick={() => changeTab("past")}>Tidligere</button>
                </div>

                <div className="shows-page__filter">
                    <label htmlFor="type-filter">Type</label>
                    <select id="type-filter" value={selectedType}
                            onChange={e => changeType(e.target.value)}>
                        <option value="ALL">Alle typer</option>
                        {Object.entries(SHOW_TYPE_LABELS).map(([value, label]) => (
                            <option key={value} value={value}>{label}</option>
                        ))}
                    </select>
                </div>
            </div>

            <ShowTable shows={visibleShows} />

            <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </section>
    );
}