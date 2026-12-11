/**
 * <a> til eksterne links — åbner i ny fane og tilføjer de påkrævede
 * rel-attributter for at undgå tabnabbing.
 *
 * Brug denne i stedet for at skrive target/rel manuelt hver gang.
 */
export default function ExternalLink({ href, children, ...props }) {
    return (
        <a href={href} target="_blank" rel="noopener noreferrer" {...props}>
            {children}
        </a>
    );
}