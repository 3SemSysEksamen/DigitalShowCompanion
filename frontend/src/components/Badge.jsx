const TYPE_TO_CLASS = {
    // Baby / hvalp
    SAERDELES_LOVENDE: 'badge--very-promising',
    LOVENDE:          'badge--promising',
    MINDRE_LOVENDE:   'badge--less-promising',

    // Quality grades
    EXCELLENT:  'badge--excellent',
    VERY_GOOD:  'badge--very-good',
    GOOD:       'badge--good',
    SUFFICIENT: 'badge--sufficient',
    DISQUALIFIED:      'badge--disqualified',
    CANNOT_BE_JUDGED:  'badge--cannot-be-judged',

    // Champion / class-level
    CK:               'badge--ck',
    JUNIOR_CERT:      'badge--junior-certificate',
    JUNIOR_RES_CERT:  'badge--junior-reserve',
    VETERAN_CERT:     'badge--veteran-certificate',
    VETERAN_RES_CERT: 'badge--veteran-reserve',

    // BIK / sex-level
    CAC:             'badge--certificate',
    RES_CAC:         'badge--reserve-certificate',
    CACIB:           'badge--cacib',
    RES_CACIB:       'badge--reserve-cacib',
    NORDIC_CERT:     'badge--nordic',
    NORDIC_RES_CERT: 'badge--nordic-reserve',

    // Breed-level
    BIR: 'badge--bir',
    BIM: 'badge--bim',
    BEST_BABY_IN_BREED:  'badge--best-baby',
    BEST_PUPPY_IN_BREED: 'badge--best-puppy',

    // Short aliases some payloads use
    EX: 'badge--excellent',
    VG: 'badge--very-good',
};

const TYPE_TO_LABEL = {
    SAERDELES_LOVENDE: 'Særdeles lovende',
    LOVENDE:          'Lovende',
    MINDRE_LOVENDE:   'Mindre lovende',

    EXCELLENT:  'Excellent',
    VERY_GOOD:  'Very good',
    GOOD:       'Good',
    SUFFICIENT: 'Sufficient',
    DISQUALIFIED:     'Disqualified',
    CANNOT_BE_JUDGED: 'Cannot be judged',

    CK:               'CK',
    JUNIOR_CERT:      'Junior Certifikat',
    JUNIOR_RES_CERT:  'Junior Reserve',
    VETERAN_CERT:     'Veteran Certifikat',
    VETERAN_RES_CERT: 'Veteran Reserve',

    CAC:             'Certifikat',
    RES_CAC:         'Reserve Certifikat',
    CACIB:           'CACIB',
    RES_CACIB:       'Reserve CACIB',
    NORDIC_CERT:     'Nordisk Certifikat',
    NORDIC_RES_CERT: 'Nordisk Reserve',

    BIR: 'BIR',
    BIM: 'BIM',
    BEST_BABY_IN_BREED:  'Racens Bedste Baby',
    BEST_PUPPY_IN_BREED: 'Racens Bedste Hvalp',

    EX: 'Excellent',
    VG: 'Very good',
};

function humanize(raw) {
    if (!raw) return '';
    return raw
        .toLowerCase()
        .split('_')
        .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
        .join(' ');
}

export default function Badge({ type, children }) {
    const raw = (type ?? children ?? '').toString().trim();
    const key = raw.toUpperCase();

    const colorClass = TYPE_TO_CLASS[key] || 'badge--default';
    // label map wins; children only as last-resort override
    const label = TYPE_TO_LABEL[key] ?? (children ?? humanize(raw));

    return (
        <span className={`badge ${colorClass}`} data-badge-type={key}>
      {label}
    </span>
    );
}