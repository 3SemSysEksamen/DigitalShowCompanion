const TYPE_TO_CLASS = {
    SAERDELES_LOVENDE: 'badge--very-promising',
    LOVENDE: 'badge--promising',
    MINDRE_LOVENDE: 'badge--less-promising',
    EXCELLENT: 'badge--excellent',
    VERY_GOOD: 'badge--very-good',
    GOOD: 'badge--good',
    SUFFICIENT: 'badge--sufficient',
    CK: 'badge--ck',
    EX: 'badge--excellent',
    VG: 'badge--very-good',
};

const TYPE_TO_LABEL = {
    SAERDELES_LOVENDE: 'Særdeles lovende',
    LOVENDE: 'Lovende',
    MINDRE_LOVENDE: 'Mindre lovende',
    EXCELLENT: 'Excellent',
    VERY_GOOD: 'Very good',
    GOOD: 'Good',
    SUFFICIENT: 'Sufficient',
    CK: 'CK',
    EX: 'Excellent',
    VG: 'Very good',
};

// Fallback: "NOGET_NYT" -> "Noget nyt"
function humanize(raw) {
    if (!raw) return '';
    return raw
        .toLowerCase()
        .split('_')
        .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
        .join(' ');
}

export default function Badge({ type, children }) {
    const key = type?.toUpperCase();
    const colorClass = TYPE_TO_CLASS[key] || 'badge--default';
    const label = children ?? TYPE_TO_LABEL[key] ?? humanize(type);

    return (
        <span className={`badge ${colorClass}`}>
            {label}
        </span>
    );
}