import { useState } from "react";
import { ApiError } from "../api/ApiFetch.js";
import ErrorMessage from "../components/ErrorMessage.jsx";
import TodayTab from "../features/myPage/TodayTab.jsx";
import FollowedDogList from "../features/follow/FollowedDogList.jsx";
import FollowedRingList from "../features/follow/FollowedRingList.jsx";
import HistoryTab from "../features/myPage/HistoryTab.jsx";

const TABS = [
    { id: "today", label: "I dag" },
    { id: "dogs", label: "Fulgte hunde" },
    { id: "rings", label: "Fulgte ringe" },
    { id: "history", label: "Historik" },
];

// "Min side" (#165). Kræver login; fanerne genbruger listerne fra følg-siderne.
export default function MyPage() {
    const [activeTab, setActiveTab] = useState("today");

    // Uden login vises samme opfordring som på følg-siderne (401-teksten fra ErrorMessage)
    if (!sessionStorage.getItem("jwtToken")) {
        return (
            <section className="followed-page">
                <h1>Min side</h1>
                <ErrorMessage title="Min side" error={new ApiError(401, "Ikke logget ind")}>
                    <a href="#/login" className="btn">Log ind</a>
                </ErrorMessage>
            </section>
        );
    }

    return (
        <section className="followed-page">
            <h1>Min side</h1>
            <div className="tabs" role="tablist" aria-label="Min side">
                {TABS.map((tab) => (
                    <button
                        key={tab.id}
                        type="button"
                        role="tab"
                        aria-selected={activeTab === tab.id}
                        className={`tabs__tab ${activeTab === tab.id ? "tabs__tab--active" : ""}`.trim()}
                        onClick={() => setActiveTab(tab.id)}
                    >
                        {tab.label}
                    </button>
                ))}
            </div>

            {activeTab === "today" && <TodayTab />}
            {activeTab === "dogs" && <FollowedDogList />}
            {activeTab === "rings" && <FollowedRingList />}
            {activeTab === "history" && <HistoryTab />}
        </section>
    );
}
