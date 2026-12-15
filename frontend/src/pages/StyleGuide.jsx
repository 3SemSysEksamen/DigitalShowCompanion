import { Component, useState } from 'react';

import Navbar from '../components/navBar/Navbar.jsx';
import Button from '../components/Button';
import Badge from '../components/Badge';
import RingBadge from '../components/badge/RingBadge.jsx';
import PlacementBadge from '../components/badge/PlacementBadge.jsx';
import { PLACEMENT_KIND } from '../components/badge/placementLabel.js';
import FollowButton from '../components/FollowButton';
import Accordion from '../components/Accordion';
import BreedCard from '../components/cards/BreedCard.jsx';
import RingCard from '../components/cards/RingCard.jsx';
import RingFilters from '../components/RingFilters';
import DogCard from '../components/cards/DogCard.jsx';

import GroupAccordion from '../features/GroupAccordion';
import DogPage from '../features/dog/DogPage.jsx';
import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import DogRow from '../components/DogRow';
import Rosette, { ROSETTES } from '../components/badge/Rosette.jsx';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import { getBreedMeta, groupClassesBySex } from '../features/breed/breedEntryMapper';
import { ShowDayProvider } from '../context/ShowDayContext.jsx'; // Tilføjet til test af DogRow

import {
    breedEntry, dogProfileShowView, dogProfileHistoryView, followedDogs, groups, ringDetails, ringListItems,
} from '../mocks/styleguideMock';
import '../StyleGuide.css';

/* ------------------------------------------------------------------
   Kitchen Sink - dev-dashboard
   ------------------------------------------------------------------ */

class Boundary extends Component {
    state = { error: null };
    static getDerivedStateFromError(error) { return { error }; }
    render() {
        if (this.state.error) return <p className="styleguide__error" role="alert">Fejl: {this.state.error.message}</p>;
        return this.props.children;
    }
}

function Section({ id, number, title, usedOn, children }) {
    return (
        <section id={id} className="styleguide__section">
            <h2>{number}. {title}</h2>
            {usedOn && <p className="text-muted">{usedOn}</p>}
            <Boundary>{children}</Boundary>
        </section>
    );
}

function Row({ children }) { return <div className="styleguide__row">{children}</div>; }
function Frame({ children }) { return <div className="styleguide__frame">{children}</div>; }
const noop = () => {};

/* ---------- Grundlag ---------- */
function TypographyDemo() {
    return (
        <>
            <h1>H1 – Ringoversigt</h1>
            <h2>H2 – Racenavn</h2>
            <h3>H3 – Hanner / Tæver</h3>
            <p>Brødtekst. Katalog over hunde, racer og ringe.</p>
            <p className="text-muted">Dæmpet tekst (.text-muted)</p>
        </>
    );
}

const PALETTE = ['--color-bg-main', '--color-bg-card', '--color-primary', '--color-primary-hover', '--color-text-main', '--color-text-muted', '--color-border'];
function PaletteDemo() {
    return (
        <ul className="styleguide__palette">
            {PALETTE.map(name => (
                <li key={name}>
                    <span className="styleguide__swatch" style={{ background: `var(${name})` }} />
                    <code>{name}</code>
                </li>
            ))}
        </ul>
    );
}

function ButtonsDemo() { return <Row><Button>Primary</Button><Button variant="outline">Outline</Button><Button disabled>Disabled</Button></Row>; }

function FollowButtonDemo() {
    const [following, setFollowing] = useState(false);
    return (
        <Row>
            <FollowButton isFollowing={following} onClick={() => setFollowing(f => !f)} />
            <span className="text-muted">Klik for at skifte ({following ? 'følger' : 'følger ikke'})</span>
        </Row>
    );
}

const GRADES = ['SAERDELES_LOVENDE', 'LOVENDE', 'MINDRE_LOVENDE', 'EXCELLENT', 'VERY_GOOD', 'GOOD', 'SUFFICIENT', 'CK', 'DISQUALIFIED'];
function BadgesDemo() {
    return (
        <>
            <Row>{GRADES.map(grade => <Badge key={grade} type={grade} />)}</Row>
            <Row><Badge type="EXCELLENT">EX</Badge><Badge type="VERY_GOOD">VG</Badge><span className="badge badge--light">Start kl 12:00</span></Row>
            {/* #171: klasseplacering, BIK-placering (inverteret) og BIR/BIM skal kunne skelnes */}
            <Row>
                {[1, 2, 3, 4, 5].map(place => <PlacementBadge key={place} place={place} />)}
            </Row>
            <Row>
                {[1, 2, 3, 4, 5].map(place => <PlacementBadge key={place} place={place} kind={PLACEMENT_KIND.SEX} />)}
                <Badge type="BIR" /><Badge type="BIM" />
            </Row>
            <Row><RingBadge label="Ring 1" /><RingBadge label="Ring 4" /><RingBadge label="Ring 12" /></Row>
        </>
    );
}

function AccordionDemo() {
    return (
        <>
            <Accordion title="Åben accordion" trailing="Start kl 12:00" defaultOpen><p className="text-muted">Indhold.</p></Accordion>
            <Accordion title="Lukket accordion"><p>Skjult indhold.</p></Accordion>
        </>
    );
}

/* ---------- Sider ---------- */
function BreedCardsDemo() { return <div className="breed-grid">{groups[0].breeds.map(breed => <BreedCard key={breed.id} breed={breed} />)}</div>; }
function GroupsPageDemo() { return groups.map((group, i) => <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />); }

function RingListPageDemo() {
    const [selected, setSelected] = useState([]);
    const locations = [...new Set(ringListItems.map(ring => ring.location.ringLocationName))];
    const toggle = (loc) => setSelected(prev => prev.includes(loc) ? prev.filter(l => l !== loc) : [...prev, loc]);
    const visible = ringListItems.filter(ring => selected.length === 0 || selected.includes(ring.location.ringLocationName));
    return (
        <>
            <RingFilters locations={locations} selected={selected} onToggle={toggle} onClear={() => setSelected([])} />
            <div className="ring-grid">{visible.map(ring => <RingCard key={ring.ringId} ring={ring} />)}</div>
        </>
    );
}

function RingDetailsPageDemo() {
    return (
        <>
            <RingHeader ring={ringDetails} />
            {ringDetails.breedsInRing.map(breed => (
                <BreedSection
                    key={breed.breedName}
                    breed={breed}
                    ringStart={ringDetails.plannedStart}
                    estimatesByEntryId={ringDetails.estimatesByEntryId || {}} // <-- Tilføjet her
                />
            ))}
        </>
    );
}

/* ---------- Rosetter ---------- */
function RosettesDemo() {
    return (
        <>
            <Row>
                {Object.keys(ROSETTES).map(type => (
                    <figure key={type} style={{ margin: 0, textAlign: 'center' }}>
                        <Rosette type={type} size={56} />
                        <figcaption className="text-muted"><code>{type}</code></figcaption>
                    </figure>
                ))}
            </Row>
            <h3>I en DogRow</h3>
            <Frame>
                <ul className="dog-list">
                    <DogRow
                        dog={{
                            id: 1, catalogueNumber: 811, name: 'BIR-vinder', grade: 'EXCELLENT', hasCk: true,
                            classPlacement: 1, sexPlacement: 1, awards: ['CK', 'BIR', 'CAC'],
                            judgedAt: '2026-11-07T11:10:00Z',
                        }}
                        isFollowing
                        onToggleFollow={noop}
                    />
                    <DogRow
                        dog={{
                            id: 2, catalogueNumber: 812, name: 'Bedste hvalp', grade: 'SAERDELES_LOVENDE',
                            classPlacement: 1, sexPlacement: 1, awards: ['BEST_PUPPY_IN_BREED'],
                            judgedAt: '2026-11-07T11:20:00Z',
                        }}
                        onToggleFollow={noop}
                    />
                </ul>
            </Frame>
        </>
    );
}

/* ---------- Dog Rows ---------- */
function DogRowsDemo() {
    const [followed, setFollowed] = useState(false);
    const [first, second] = ringDetails.breedsInRing[0].classes[0].dogs;

    return (
        <>
            <h3>Uden Context (Global side)</h3>
            <p className="text-muted">Her er showDayId null, så klik navigerer til #/dog/:id</p>
            <Frame>
                <ul className="dog-list">
                    <DogRow dog={{ id: 999, catalogueNumber: 1, name: 'Global hund (klik mig)' }} />
                </ul>
            </Frame>

            <h3>Med Context (Showday side)</h3>
            <p className="text-muted">Her sætter vi showDayId=7, så klik navigerer til #/showday/7/dog/:id</p>
            <ShowDayProvider showDayId={7}>
                <Frame>
                    <ul className="dog-list">
                        <DogRow dog={first} />
                        <DogRow dog={second} />
                        <DogRow
                            dog={{ id: 3, catalogueNumber: 813, name: 'Med follow-knap', plannedEntrance: '10:03' }}
                            isFollowing={followed}
                            onToggleFollow={() => setFollowed(f => !f)}
                        />
                    </ul>
                </Frame>
            </ShowDayProvider>
        </>
    );
}

function BreedEntryPageDemo() {
    const [followedIds, setFollowedIds] = useState(new Set([202]));
    const { ringName, plannedStart } = getBreedMeta(breedEntry.classesInBreed);
    const toggle = (id) => setFollowedIds(prev => { const n = new Set(prev); n.has(id) ? n.delete(id) : n.add(id); return n; });
    return (
        <>
            <BreedHeader name={breedEntry.name} imageUrl={breedEntry.imageUrl} ringName={ringName} plannedStart={plannedStart} judges={['Jane Doe']} aboutUrl="https://www.dkk.dk" />
            {groupClassesBySex(breedEntry.classesInBreed).map(group => <SexSection key={group.sex} sex={group.sex} classes={group.classes} followedIds={followedIds} onToggleFollow={toggle} />)}
        </>
    );
}

function FollowedDogPageDemo() {
    return (
        <>
            <div className="tabs">
                <button type="button" className="tabs__tab tabs__tab--active">Hunde jeg følger</button>
                <button type="button" className="tabs__tab" disabled>Mine hunde</button>
            </div>
            <div className="dog-grid">
                {followedDogs.map(dog => <DogCard key={dog.id} dog={dog} onUnfollow={noop} />)}
            </div>
        </>
    );
}

/* ---------- Dog Pages (De 2 Views) ---------- */

function DogPageShowViewDemo() {
    return (
        <ShowDayProvider showDayId={7}>
            <Frame>
                <DogPage dog={dogProfileShowView} viewMode="show" />
            </Frame>
        </ShowDayProvider>
    );
}

function DogPageHistoryViewDemo() {
    return (
        <Frame>
            <DogPage dog={dogProfileHistoryView} viewMode="history" />
        </Frame>
    );
}

function StatesDemo() {
    return (
        <>
            <p>Henter ringoversigt...</p>
            <p className="error">Kunne ikke hente ringene fra serveren.</p>
            <p>Du følger ingen hunde endnu.</p>
        </>
    );
}

/* ---------- Sektioner ---------- */
export const SECTIONS = [
    { id: 'typography', title: 'Typografi', Demo: TypographyDemo },
    { id: 'palette', title: 'Farver', Demo: PaletteDemo },
    { id: 'buttons', title: 'Buttons', usedOn: 'components/Button', Demo: ButtonsDemo },
    { id: 'follow', title: 'Follow button', usedOn: 'components/FollowButton', Demo: FollowButtonDemo },
    { id: 'badges', title: 'Badges', usedOn: 'components/Badge, RingBadge, PlacementBadge', Demo: BadgesDemo },
    { id: 'rosettes', title: 'Rosetter', usedOn: 'components/badge/Rosette (DogRow)', Demo: RosettesDemo },
    { id: 'accordion', title: 'Accordion', usedOn: 'components/Accordion', Demo: AccordionDemo },
    { id: 'breed-cards', title: 'Breed cards', usedOn: 'components/BreedCard', Demo: BreedCardsDemo },
    { id: 'groups-page', title: 'Side: Grupper (#/groups)', Demo: GroupsPageDemo },
    { id: 'ring-list-page', title: 'Side: Ringoversigt', Demo: RingListPageDemo },
    { id: 'ring-details-page', title: 'Side: Ring', Demo: RingDetailsPageDemo },
    { id: 'dog-rows', title: 'Hunde-rækker (Context vs Global)', Demo: DogRowsDemo },
    { id: 'breed-entry-page', title: 'Side: Race', Demo: BreedEntryPageDemo },
    { id: 'followed-page', title: 'Side: Fulgte hunde (#/follows)', Demo: FollowedDogPageDemo },
    { id: 'dog-page-context', title: 'Side: Hund (Show View)', usedOn: 'DogDetailsPage med showdayId', Demo: DogPageShowViewDemo },
    { id: 'dog-page-history', title: 'Side: Hund (Global History View)', usedOn: 'DogDetailsPage uden showdayId', Demo: DogPageHistoryViewDemo },
    { id: 'states', title: 'Loading / fejl / tom', Demo: StatesDemo },
];

function Contents() {
    const jumpTo = (id) => document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
    return (
        <nav aria-label="Indhold">
            <ul className="styleguide__toc">
                {SECTIONS.map(({ id, title }) => (
                    <li key={id}><button type="button" className="styleguide__toc-link" onClick={() => jumpTo(id)}>{title}</button></li>
                ))}
            </ul>
        </nav>
    );
}

export default function StyleGuide() {
    return (
        <>
            {/* OBS: route prop er nødvendig for active state */}
            <Navbar route="#/styleguide" />
            <main className="app-container styleguide">
                <h1>Style Guide</h1>
                <p className="text-muted">Dev-dashboard - ikke med i production.</p>
                <Contents />
                {SECTIONS.map(({ id, title, usedOn, Demo }, i) => (
                    <Section key={id} id={id} number={i + 1} title={title} usedOn={usedOn}>
                        <Demo />
                    </Section>
                ))}
            </main>
        </>
    );
}