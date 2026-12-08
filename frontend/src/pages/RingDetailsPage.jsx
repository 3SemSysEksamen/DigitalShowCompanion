import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import { mockRingDetails } from '../mocks/mockRingDetails';

export default function RingDetailsPage() {
    const ring = mockRingDetails;

    return (
        <section className="ring-page">
            <RingHeader ring={ring} />
            {ring.breeds.map(breed => (
                <BreedSection key={breed.breedName} breed={breed} />
            ))}
        </section>
    );
}