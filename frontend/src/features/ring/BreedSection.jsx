import GroupBySex from './GroupBySex.jsx';

const SEXES = ['M', 'F'];

const classesForSex = (breed, sex) => breed.classes.filter(c => c.sex === sex);

export default function BreedSection({ breed }) {
    return (
        <section className="breed-section">
            <header className="breed-section__header">
                <h2>{breed.breedName}</h2>
                {/*
                    ÆNDRET: dead button fjernet — den havde ingen onClick og
                    gjorde ingenting når man klikkede.

                    ERIK: (kræver backend-ændring for at kunne
                    genindsættes): for at "Gå til race" kan virke, skal
                    RingBreedDTO have breedId + showDayId med. I dag har den
                    kun breedName som streng. Overvej:
                      record RingBreedDTO(int breedId, String breedName, List<RingClassDTO> classes)
                    og send showDayId med fra RingDetailsDTO. Så kan knappen
                    blive <a href="#/showday/{showDayId}/breed/{breedId}">.
                */}
            </header>

            {SEXES.map(sex => {
                const classes = classesForSex(breed, sex);
                return classes.length > 0 && <GroupBySex key={sex} sex={sex} classes={classes} />;
            })}
        </section>
    );
}