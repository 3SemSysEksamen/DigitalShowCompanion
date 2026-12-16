import FollowNavigation from "../components/FollowNavigation.jsx";
import FollowedDogList from "../features/follow/FollowedDogList.jsx";

export default function FollowedDogPage() {
    return (
        <section className="followed-page">
            <FollowNavigation active="dogs" />
            <FollowedDogList />
        </section>
    );
}
