import ClassAccordion from "./ClassAccordion.jsx";

const SEX_LABEL = { M: 'Hanner', F: 'Tæver' };

export default function GroupBySex({ sex, classes, ringStart, estimatesByEntryId, followedIds,
                                       onToggleFollow }) {
    return (
        <section className="sex-group">
            <h3 className="sex-divider">{SEX_LABEL[sex]}</h3>
            {classes.map(ringClass => (
                <ClassAccordion
                    key={ringClass.dogClass}
                    ringClass={ringClass}
                    ringStart={ringStart}
                    estimatesByEntryId={estimatesByEntryId}
                    followedIds={followedIds}            // <-- NYT
                    onToggleFollow={onToggleFollow}      // <-- NYT
                />
            ))}
        </section>
    );
}