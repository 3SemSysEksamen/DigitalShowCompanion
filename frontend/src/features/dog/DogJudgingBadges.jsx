import Badge from '../../components/Badge.jsx';

/**
 * Renderer ét Badge pr. bedømmelse (grade).
 * Filtrerer nulls væk — backend kan sende `judgings: [null]` for
 * hunde der endnu ikke er bedømt.
 */
export default function DogJudgingBadges({ judgings = [] }) {
    const grades = judgings
        .filter(Boolean)
        .map(j => j.grade)
        .filter(Boolean);

    if (grades.length === 0) return null;

    return (
        <div className="dog-page__badges">
            {grades.map((grade, i) => (
                <Badge key={`${grade}-${i}`} type={grade} />
            ))}
        </div>
    );
}