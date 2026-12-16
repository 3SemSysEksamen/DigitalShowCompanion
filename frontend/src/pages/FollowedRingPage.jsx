import FollowNavigation from "../components/FollowNavigation.jsx";
import FollowedRingList from "../features/follow/FollowedRingList.jsx";

export default function FollowedRingPage() {
    return (
        <section className="followed-page">
            <FollowNavigation active="rings" />
            <FollowedRingList />
        </section>
    );
}
