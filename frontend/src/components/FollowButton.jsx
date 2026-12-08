import Button from "./Button.jsx";

export default function FollowButton({ isFollowing, onClick }) {
    return (
        <Button
            variant={isFollowing ? `primary` : `outline`}
            className="follow-button"
            onClick={onClick}
        >
            {isFollowing ? `★ Følger` : `☆ Følg`}
        </Button>
    );
}