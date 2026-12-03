import Navbar from '../components/Navbar';
import Button from '../components/Button';
import Badge from '../components/Badge';
import RingCard from '../components/RingCard';
import RingBadge from '../components/RingBadge';
import Accordion from '../components/Accordion';
import BreedCard from '../components/BreedCard';
import DogRow from '../features/ring/DogRow';
import GroupAccordion from '../features/ring/GroupAccordion';

// To this:
import { mockRingsList } from '../mocks/mockRingsList';
import { groupsMock } from '../mocks/groupsMock';
import { mockRingOverview } from '../mocks/mockRingOverview';

/* Kitchen Sink - dump af alle components for styling  */
export default function StyleGuide() {
    const sampleDogs = mockRingOverview.breedsInRing[0].classes[0].dogs;

    return (
        <>
            <Navbar />
            <main className="app-container" style={{ paddingBottom: 80 }}>
                <h1>Style Guide</h1>
                <p className="text-muted">Dev dashboard — not linked in production.</p>

                {/* 1. BUTTONS */}
                <section style={{ marginTop: 48 }}>
                    <h2>1. Buttons</h2>
                    <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                        <Button>Primary</Button>
                        <Button variant="outline">Outline</Button>
                        <Button disabled>Disabled</Button>
                    </div>
                </section>

                {/* 2. BADGES */}
                <section style={{ marginTop: 48 }}>
                    <h2>2. Badges (DKK grades)</h2>
                    <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                        <Badge type="EXCELLENT" />
                        <Badge type="VERY_GOOD" />
                        <Badge type="GOOD" />
                        <Badge type="SUFFICIENT" />
                        <Badge type="CK" />
                    </div>
                </section>

                {/* 3. RING BADGES (small tags for breed cards) */}
                <section style={{ marginTop: 48 }}>
                    <h2>3. Ring Badges</h2>
                    <div style={{ display: 'flex', gap: 10 }}>
                        <RingBadge label="Ring 1" />
                        <RingBadge label="Ring 4" />
                        <RingBadge label="Ring 12" />
                    </div>
                </section>

                {/* 4. RING CARDS */}
                <section style={{ marginTop: 48 }}>
                    <h2>4. Ring Cards</h2>
                    <div className="ring-grid">
                        {mockRingsList.slice(0, 3).map(ring => (
                            <RingCard
                                key={ring.ringId}
                                ring={{
                                    name: ring.ringName,
                                    startTime: ring.plannedStart,
                                    breeds: ring.breedNames,
                                }}
                            />
                        ))}
                    </div>
                </section>

                {/* 5. STANDALONE ACCORDION */}
                <section style={{ marginTop: 48 }}>
                    <h2>5. Accordion</h2>
                    <Accordion title="Eksempel på accordion" trailing="Start kl. 12:00" defaultOpen>
                        <p className="text-muted">
                            Lorem ipsum dolor sit amet, consectetur adipiscing elit.
                            Sed do eiusmod tempor incididunt ut labore.
                        </p>
                    </Accordion>
                    <Accordion title="Lukket accordion">
                        <p>Dette indhold er skjult.</p>
                    </Accordion>
                </section>

                {/* 6. BREED CARDS */}
                <section style={{ marginTop: 48 }}>
                    <h2>6. Breed Cards</h2>
                    <div className="breed-grid">
                        {groupsMock[0].breeds.map(breed => (
                            <BreedCard key={breed.id} breed={breed} />
                        ))}
                    </div>
                </section>

                {/* 7. GROUP ACCORDIONS */}
                <section style={{ marginTop: 48 }}>
                    <h2>7. Group Accordions</h2>
                    {groupsMock.map((group, i) => (
                        <GroupAccordion
                            key={group.groupNumber}
                            group={group}
                            defaultOpen={i === 0}
                        />
                    ))}
                </section>

                {/* 8. DOG ROWS */}
                <section style={{ marginTop: 48 }}>
                    <h2>8. Dog Rows</h2>
                    <div style={{ background: 'white', padding: 16, borderRadius: 6 }}>
                        {sampleDogs.map(dog => (
                            <DogRow key={dog.dogId} dog={dog} />
                        ))}
                    </div>
                </section>
            </main>
        </>
    );
}