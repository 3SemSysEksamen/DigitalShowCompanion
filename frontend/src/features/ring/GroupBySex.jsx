import ClassAccordion from "./ClassAccordion.jsx";

const SEX_LABEL = { M: 'Hanner', F: 'Tæver' };

export default function GroupBySex({ sex, classes }) {
    return (
        <section className="sex-group">
            <h3 className="sex-divider">{SEX_LABEL[sex]}</h3>
            {classes.map(ringClass => (
                <ClassAccordion key={ringClass.dogClass} ringClass={ringClass} />
            ))}
        </section>
    );
}