import React from 'react';
import Accordion from '../components/Accordion';
import {mockRingOverview, mockRingOverviews} from '../mocks/mockRingOverview';

export default function RingPage({ ringId }) {

    const data = mockRingOverviews[ringId];

    return (
        <div className="app-container">
            {/* Header */}
            <header className="ring-header">
                <h1>{data.ringName}</h1>
                <p className="text-muted">
                    Dommer: {data.judgesInRing.map(j => j.name).join(', ')}
                </p>
                <div className="ring-header__meta">
                    <span className="badge badge--light">Start kl {data.plannedStart}</span>
                    <span className="badge badge--primary">{data.ringLocation}</span>
                </div>
            </header>

            {/* Breed Loop */}
            {data.breedsInRing.map(breed => (
                <section key={breed.breedName} className="breed-section">

                    <div className="breed-section__header">
                        <h2>{breed.breedName}</h2>
                        <button className="btn">Gå til race</button>
                    </div>

                    {/* Sex Loop */}
                    {['M', 'F'].map(sex => {
                        const classesForSex = breed.classes.filter(c => c.sex === sex);
                        if (classesForSex.length === 0) return null;

                        return (
                            <div key={sex}>
                                <h3 className="sex-divider">
                                    {sex === 'M' ? 'Hanner' : 'Tæver'}
                                </h3>

                                {/* Class Loop */}
                                {classesForSex.map(cls => (
                                    <Accordion
                                        key={`${breed.breedName}-${sex}-${cls.className}`}
                                        title={cls.className}
                                        trailing={cls.plannedStart ? `Start kl ${cls.plannedStart}` : null}
                                        defaultOpen={cls.dogs.length > 0} // Auto-open if there are dogs
                                    >
                                        <div className="dog-list">
                                            {cls.dogs.length === 0 ? (
                                                <div className="text-muted" style={{ padding: '10px 0' }}>
                                                    Ingen hunde tilmeldt
                                                </div>
                                            ) : (
                                                cls.dogs.map(dog => (
                                                    <div key={dog.dogId} className="dog-row">

                                                        <div className="dog-row__info">
                                                            <div className="dog-row__cat-num">
                                                                {dog.catalogueNumber || '---'}
                                                            </div>
                                                            <div>
                                                                <div className="dog-row__name">{dog.name}</div>

                                                                {/* Badges / Markers */}
                                                                <div className="dog-row__markers">
                                                                    {dog.grade && <span className="marker-grade">{dog.grade}</span>}
                                                                    {dog.hasCk && <span className="marker-ck">CK</span>}
                                                                    {dog.critique && <span className="marker-critique">Kritik</span>}
                                                                </div>

                                                                {dog.judgedAt && (
                                                                    <div className="text-muted" style={{ fontSize: '0.75rem', marginTop: '4px' }}>
                                                                        Bedømt kl {new Date(dog.judgedAt).toLocaleTimeString('da-DK', { hour: '2-digit', minute: '2-digit' })}
                                                                    </div>
                                                                )}
                                                            </div>
                                                        </div>

                                                        <div className="dog-row__actions">
                                                            <button className="btn btn--outline">Følg</button>
                                                        </div>

                                                    </div>
                                                ))
                                            )}
                                        </div>
                                    </Accordion>
                                ))}
                            </div>
                        );
                    })}
                </section>
            ))}
        </div>
    );
}