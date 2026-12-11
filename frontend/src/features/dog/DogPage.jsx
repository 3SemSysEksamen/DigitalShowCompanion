import Profile from '../../components/Profile.jsx';
import DefinitionList from '../../components/DefinitionList.jsx';
import { toImageSrc } from '../../utils/imageSrc.js';
import DogJudgingBadges from './DogJudgingBadges.jsx';
import DogRingBadges from './DogRingBadges.jsx';
import DogCritiqueDialog from './DogCritiqueDialog.jsx';
import DogBreederContact from './DogBreederContact.jsx';
import DogHistory from './DogHistory.jsx';
import { PhoneIcon, LinkIcon, PawIcon } from '../../components/Icons.jsx';

/**
 * Detaljeside for én hund.
 *
 * @param {Object} dog - DogDTO
 * @param {'show' | 'history'} viewMode - Afgør om vi viser dagens resultater eller hele historikken.
 */
export default function DogPage({ dog, viewMode = 'show' }) {
    if (!dog) return null;

    const imageSrc = dog.picture ? toImageSrc(dog.picture) : dog.imageUrl;
    const nickname = dog.nickname ?? dog.nickName;
    const sex = dog.Sex ?? dog.sex;
    const title = nickname ? (
        <>
            {dog.name}
            <PawIcon className="icon-inline" />
            {nickname}
        </>
    ) : (
        dog.name
    );

    return (
        <Profile title={title}>
            {imageSrc
                ? <img src={imageSrc} alt={dog.name} />
                : <p className="text-muted">Intet billede</p>}

            <DefinitionList items={[
                { term: 'Født',  description: dog.birthDate },
                { term: 'Køn',   description: sex },
                { term: 'Race',  description: dog.breed },
            ]} />

            {viewMode === 'show' ? (
                // View 1: Dagens udstilling
                <>
                    <DogJudgingBadges judgings={dog.judgings} />
                    <DogRingBadges showings={dog.dogShowingDTOList} />

                    <div className="dog-page__actions">
                        <DogCritiqueDialog judgings={dog.judgings} />
                    </div>
                </>
            ) : (
                // View 2: Global historik
                <DogHistory judgings={dog.judgings} />
            )}

            <DogBreederContact breeder={dog.breeder} />
        </Profile>
    );
}