// NYT: importerer ikke useState længere — det blev aldrig brugt.
// NYT: `children` er en prop, ikke et andet argument. Det var derfor
// DogPage's indhold aldrig blev vist.

export default function Profile({ title, children }) {
    return (
        <article className="profile">
            <h3>{title}</h3>
            {children}
        </article>
    )
}