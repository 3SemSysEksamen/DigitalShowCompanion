export default function Badge({ type, children }) {
    // mapper backend Enum string til CSS klassen
    const typeToClass = {
        'SAERDELES_LOVENDE': 'badge--very-promising',
        'LOVENDE' : 'badge--promising',
        'MINDRE_LOVENDE' : 'badge--less-promising',
        'EXCELLENT': 'badge--excellent',
        'VERY_GOOD': 'badge--very-good',
        'GOOD': 'badge--good',
        'SUFFICIENT': 'badge--sufficient',
        'CK': 'badge--ck',
        'EX': 'badge--excellent',
        'VG': 'badge--very-good',
    };

    const colorClass = typeToClass[type?.toUpperCase()] || 'badge--default';

    return (
        <span className={`badge ${colorClass}`}>
            {children || type}
        </span>
    );
}