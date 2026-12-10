import { Component, useState } from 'react';

import Navbar from '../components/Navbar';
import Button from '../components/Button';
import Badge from '../components/Badge';
import RingBadge from '../components/RingBadge';
import FollowButton from '../components/FollowButton';
import Accordion from '../components/Accordion';
import BreedCard from '../components/BreedCard';
import RingCard from '../components/RingCard';
import RingFilters from '../components/RingFilters';
import DogCard from '../components/DogCard';
import Profile from '../components/Profile';

import GroupAccordion from '../features/GroupAccordion';
import DogPage from '../features/dog/DogPage.jsx';
import RingHeader from '../features/ring/RingHeader';
import BreedSection from '../features/ring/BreedSection';
import DogRow from '../components/DogRow';
import BreedHeader from '../features/breed/BreedHeader';
import SexSection from '../features/breed/SexSection';
import { getBreedMeta, groupClassesBySex } from '../features/breed/breedEntryMapper';

import {
    breedEntry, dogProfile, followedDogs, groups, ringDetails, ringListItems,
} from '../mocks/styleguideMock';
import '../StyleGuide.css';

/* ------------------------------------------------------------------
   Kitchen Sink - dev-dashboard med ALLE komponenter, features og sider.

   - Åbnes på #/styleguide (kun i `npm run dev`).
   - Data kommer fra mocks/styleguideMock.js i backendens rigtige DTO-form.
   - Hver sektion står i en error boundary: knækker én komponent, vises en
     rød boks med fejlen i stedet for at hele siden bliver hvid.
   - Indholdsfortegnelsen bruger scrollIntoView og IKKE <a href="#id">,
     fordi hash'en bruges til routing (#/styleguide).
   - NY: styleguide.css. Hvorfor ? -> Hvis man roder med styling, kommer man
     aldrig til at pushe noget eksperimentielt til andres arbejde ved uheld.
   ------------------------------------------------------------------ */

// NYT: Boundary -> lader hver component render, giver en fejlbesked i stedet for hele siden crasher
class Boundary extends Component {
    state = { error: null };

    static getDerivedStateFromError(error) {
        return { error };
    }

    render() {
        if (this.state.error) {
            return (
                <p className="styleguide__error" role="alert">
                    Denne sektion kan ikke rendere: {this.state.error.message}
                </p>
            );
        }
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

function Row({ children }) {
    return <div className="styleguide__row">{children}</div>;
}

function Frame({ children }) {
    return <div className="styleguide__frame">{children}</div>;
}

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

const PALETTE = [
    '--color-bg-main', '--color-bg-card', '--color-primary', '--color-primary-hover',
    '--color-text-main', '--color-text-muted', '--color-border',
];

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

function ButtonsDemo() {
    return (
        <Row>
            <Button>Primary</Button>
            <Button variant="outline">Outline</Button>
            <Button disabled>Disabled</Button>
        </Row>
    );
}

function FollowButtonDemo() {
    const [following, setFollowing] = useState(false);

    return (
        <Row>
            <FollowButton isFollowing={following} onClick={() => setFollowing(f => !f)} />
            <span className="text-muted">Klik for at skifte ({following ? 'følger' : 'følger ikke'})</span>
        </Row>
    );
}

const GRADES = ['EXCELLENT', 'VERY_GOOD', 'GOOD', 'SUFFICIENT', 'CK', 'DISQUALIFIED'];

function BadgesDemo() {
    return (
        <>
            <Row>
                {GRADES.map(grade => <Badge key={grade} type={grade} />)}
            </Row>
            <Row>
                <Badge type="EXCELLENT">EX</Badge>
                <Badge type="VERY_GOOD">VG</Badge>
                <span className="badge badge--light">Start kl 12:00</span>
                <span className="badge badge--primary">Hal M</span>
            </Row>
            <Row>
                <RingBadge label="Ring 1" />
                <RingBadge label="Ring 4" />
                <RingBadge label="Ring 12" />
            </Row>
        </>
    );
}

function AccordionDemo() {
    return (
        <>
            <Accordion title="Åben accordion" trailing="Start kl 12:00" defaultOpen>
                <p className="text-muted">Indhold i accordion'en.</p>
            </Accordion>
            <Accordion title="Lukket accordion">
                <p>Skjult indhold.</p>
            </Accordion>
        </>
    );
}

/* ---------- Groups page ---------- */

function BreedCardsDemo() {
    return (
        <div className="breed-grid">
            {groups[0].breeds.map(breed => <BreedCard key={breed.id} breed={breed} />)}
        </div>
    );
}

function GroupsPageDemo() {
    return groups.map((group, i) => (
        <GroupAccordion key={group.groupNumber} group={group} defaultOpen={i === 0} />
    ));
}

/* ---------- Ring list page ---------- */

function RingListPageDemo() {
    const [selected, setSelected] = useState([]);
    const locations = [...new Set(ringListItems.map(ring => ring.location.ringLocationName))];

    const toggle = (location) =>
        setSelected(prev => prev.includes(location) ? prev.filter(l => l !== location) : [...prev, location]);

    const visible = ringListItems.filter(ring =>
        selected.length === 0 || selected.includes(ring.location.ringLocationName));

    return (
        <>
            <RingFilters
                locations={locations}
                selected={selected}
                onToggle={toggle}
                onClear={() => setSelected([])}
            />
            <div className="ring-grid">
                {visible.map(ring => <RingCard key={ring.ringId} ring={ring} />)}
            </div>
        </>
    );
}

/* ---------- Ring details page ---------- */

function RingDetailsPageDemo() {
    return (
        <>
            <RingHeader ring={ringDetails} />
            {ringDetails.breedsInRing.map(breed => (
                <BreedSection key={breed.breedName} breed={breed} />
            ))}
        </>
    );
}

/* ---------- Dog rows (ring-siden vs. race-siden) ---------- */
function DogRowsDemo() {
    const [followed, setFollowed] = useState(false);
    const [first, second, third] = ringDetails.breedsInRing[0].classes[0].dogs;

    return (
        <>
            <h3>components/DogRow</h3>
            <Frame>
                <ul className="dog-list">
                    <DogRow dog={first} />
                    <DogRow dog={second} />
                    <DogRow dog={third} />
                </ul>
            </Frame>

            <h3>components/DogRow (med follow-knap aktiveret)</h3>
            <Frame>
                {/* Her simulerer vi de props som DogSummaryRow plejede at tage */}
                <DogRow
                    dog={{ id: 1, catalogueNumber: 811, name: 'Bedømt hund', grade: 'EXCELLENT', gradeLabel: 'EX', hasCk: true, critique: 'ja' }}
                    isFollowing={followed}
                    onToggleFollow={() => setFollowed(f => !f)}
                />
                <DogRow
                    dog={{ id: 2, catalogueNumber: 812, name: 'Ubedømt hund', plannedEntrance: '10:03' }}
                    onToggleFollow={noop}
                />
            </Frame>
        </>
    );
}
/* ---------- Breed entry page ---------- */

function BreedEntryPageDemo() {
    const [followedIds, setFollowedIds] = useState(new Set([202]));
    const { ringName, plannedStart } = getBreedMeta(breedEntry.classesInBreed);

    const toggle = (dogId) => setFollowedIds(prev => {
        const next = new Set(prev);
        if (next.has(dogId)) next.delete(dogId);
        else next.add(dogId);
        return next;
    });

    return (
        <>
            <BreedHeader
                name={breedEntry.name}
                imageUrl={breedEntry.imageUrl}
                ringName={ringName}
                plannedStart={plannedStart}
                judges={['Jane Doe']}
                aboutUrl="https://www.dkk.dk"
            />
            {groupClassesBySex(breedEntry.classesInBreed).map(group => (
                <SexSection
                    key={group.sex}
                    sex={group.sex}
                    classes={group.classes}
                    followedIds={followedIds}
                    onToggleFollow={toggle}
                />
            ))}
        </>
    );
}

/* ---------- Followed dogs page ---------- */

function FollowedDogPageDemo() {
    return (
        <>
            {/* Tabs står inline i FollowedDogPage - markup kopieret hertil */}
            <div className="tabs">
                <button type="button" className="tabs__tab tabs__tab--active">Hunde jeg følger</button>
                <button type="button" className="tabs__tab" disabled>Mine hunde</button>
            </div>
            <div className="dog-grid">
                {followedDogs.map(dog => <DogCard key={dog.id} dog={dog} onUnfollow={noop} />)}
                <DogCard dog={followedDogs[0]} />
            </div>
        </>
    );
}

/* ---------- Dog page (stub) + tilstande ---------- */

function DogPageDemo() {
    return (
        <>
            {/*
                OBS: dogProfile har `picture: null`, så DogPage
                renderer "Intet billede".
            */}
            <DogPage dog={dogProfile} />
            <Profile title="Profile (tom)" />
        </>
    );
}

function StatesDemo() {
    return (
        <>
            <p>Henter ringoversigt...</p>
            {/* FLAG (ikke ændret): .error er brugt flere steder i app'en,
                men er ikke stylet i index.css. Ser sort ud i dag. */}
            <p className="error">Kunne ikke hente ringene fra serveren.</p>
            <p>Du følger ingen hunde endnu.</p>
        </>
    );
}

/* ---------- Sektioner (rækkefølge = rækkefølge på siden) ---------- */

export const SECTIONS = [
    { id: 'typography', title: 'Typografi', Demo: TypographyDemo },
    { id: 'palette', title: 'Farver', Demo: PaletteDemo },
    { id: 'buttons', title: 'Buttons', usedOn: 'components/Button', Demo: ButtonsDemo },
    { id: 'follow', title: 'Follow button', usedOn: 'components/FollowButton', Demo: FollowButtonDemo },
    { id: 'badges', title: 'Badges', usedOn: 'components/Badge, RingBadge', Demo: BadgesDemo },
    { id: 'accordion', title: 'Accordion', usedOn: 'components/Accordion', Demo: AccordionDemo },
    { id: 'breed-cards', title: 'Breed cards', usedOn: 'components/BreedCard', Demo: BreedCardsDemo },
    { id: 'groups-page', title: 'Side: Grupper (#/groups)', usedOn: 'pages/GroupsPage → features/GroupAccordion', Demo: GroupsPageDemo },
    { id: 'ring-list-page', title: 'Side: Ringoversigt (#/ring-list)', usedOn: 'pages/RingListPage → RingFilters, RingCard', Demo: RingListPageDemo },
    { id: 'ring-details-page', title: 'Side: Ring (#/ring/:id)', usedOn: 'pages/RingDetailsPage → RingHeader, BreedSection, GroupBySex, ClassAccordion', Demo: RingDetailsPageDemo },
    { id: 'dog-rows', title: 'Hunde-rækker', usedOn: 'ring/DogRow og components/DogSummaryRow (næsten ens - bør slås sammen)', Demo: DogRowsDemo },
    { id: 'breed-entry-page', title: 'Side: Race (#/showday/:id/breed/:id)', usedOn: 'pages/BreedEntryPage → BreedHeader, SexSection', Demo: BreedEntryPageDemo },
    { id: 'followed-page', title: 'Side: Fulgte hunde (#/follows)', usedOn: 'pages/FollowedDogPage → DogCard', Demo: FollowedDogPageDemo },
    { id: 'dog-page', title: 'Side: Hund (#/dog) - stub', usedOn: 'pages/DogDetailsPage → features/DogPage → Profile', Demo: DogPageDemo },
    { id: 'states', title: 'Loading / fejl / tom', usedOn: 'Bruges på tværs af siderne', Demo: StatesDemo },
];

function Contents() {
    const jumpTo = (id) => document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });

    return (
        <nav aria-label="Indhold">
            <ul className="styleguide__toc">
                {SECTIONS.map(({ id, title }) => (
                    <li key={id}>
                        <button type="button" className="styleguide__toc-link" onClick={() => jumpTo(id)}>
                            {title}
                        </button>
                    </li>
                ))}
            </ul>
        </nav>
    );
}

export default function StyleGuide() {
    return (
        <>
            <Navbar />
            <main className="app-container styleguide">
                <h1>Style Guide</h1>
                <p className="text-muted">
                    Dev-dashboard - ikke med i production. Rød stiplet boks = komponenten crasher på rigtig backend-data.
                </p>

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