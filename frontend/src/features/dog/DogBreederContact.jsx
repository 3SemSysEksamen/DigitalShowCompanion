import ExternalLink from '../../components/ExternalLink.jsx';
import {PhoneIcon} from '../../components/icons.jsx';
import {LinkIcon} from '../../components/icons.jsx';

// DEMO-PLACEHOLDER:
// BreederDTO har felterne `phone` og `link`, men for nuværende demo-data
// er de ikke udfyldt. Til vores live-demo for DKK falder vi derfor tilbage
// til DKK's telefonnummer og koebhund.dk.
//
// NÅR VI GÅR I PRODUKTION (eller når rigtige data er på plads):
//   - Slet DKK_DEMO_*-konstanterne.
//   - Den betingede rendering nedenfor sørger selv for at skjule felter,
//     der ikke er udfyldt — der skal ikke ændres andet.
const DKK_DEMO_PHONE = '56 18 81 00';
const DKK_DEMO_LINK  = 'https://koebhund.dk';

/**
 * Opdrætterens kontaktinfo: telefon og hjemmeside, vist med ikoner
 * i stedet for tekst-labels.
 *
 * Felterne skjules individuelt, hvis de ikke findes. Telefonnummeret
 * wrappes i tel:-link, så det kan trykkes på mobil.
 */
export default function DogBreederContact({ breeder }) {
    const phone = breeder?.phone ?? DKK_DEMO_PHONE;
    const link  = breeder?.link  ?? DKK_DEMO_LINK;

    if (!phone && !link) return null;

    return (
        <section className="dog-page__breeder">
            <h4>Opdrætter</h4>
            <ul className="dog-page__contact">
                {phone && (
                    <li>
                        <PhoneIcon aria-hidden="true" />
                        <a href={`tel:${phone.replace(/\s+/g, '')}`}>{phone}</a>
                    </li>
                )}
                {link && (
                    <li>
                        <LinkIcon aria-hidden="true" />
                        <ExternalLink href={link}>
                            {link.replace(/^https?:\/\//, '')}
                        </ExternalLink>
                    </li>
                )}
            </ul>
        </section>
    );
}