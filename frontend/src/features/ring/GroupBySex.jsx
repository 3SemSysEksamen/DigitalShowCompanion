import ClassAccordion from './ClassAccordion.jsx';
import SexWinnersAccordion from '../results/SexWinnersAccordion.jsx';
import { useRingContext } from '../../context/RingContext.jsx';

const SEX_LABEL = { M: 'Hanner', F: 'Tæver' };

export default function GroupBySex({ sex, classes, ringStart }) {
    const { followedIds, onToggleFollow } = useRingContext();

    return (
        <section className="sex-group">
            <h3 className="sex-divider">{SEX_LABEL[sex]}</h3>
            {classes.map(ringClass => (
                <ClassAccordion
                    key={ringClass.dogClass}
                    ringClass={ringClass}
                    ringStart={ringStart}
                />
            ))}
            <SexWinnersAccordion
                uppercase
                sex={sex}
                classes={classes}
                followedIds={followedIds}
                onToggleFollow={onToggleFollow}
            />
        </section>
    );
}