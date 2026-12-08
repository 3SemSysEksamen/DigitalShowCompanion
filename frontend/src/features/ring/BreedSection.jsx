import Button from '../../components/Button';
import GroupBySex from './GroupBySex.jsx';

const SEXES = ['M', 'F'];

const classesForSex = (breed, sex) => breed.classes.filter(c => c.sex === sex);

export default function BreedSection({ breed }) {
    return (
        <section className="breed-section">
            <header className="breed-section__header">
                <h2>{breed.breedName}</h2>
                <Button>Gå til race</Button>
            </header>

            {SEXES.map(sex => {
                const classes = classesForSex(breed, sex);
                return classes.length > 0 && <GroupBySex key={sex} sex={sex} classes={classes} />;
            })}
        </section>
    );
}