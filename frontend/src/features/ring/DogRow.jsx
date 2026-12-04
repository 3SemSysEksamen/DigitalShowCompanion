export default function DogRow({ dog }) {
    return (
        <div className="dog-row">
            <div className="dog-row__info">
                <div className="dog-row__cat-num">
                    {dog.catalogueNumber || '---'}
                </div>
                <div>
                    <div className="dog-row__name">{dog.name}</div>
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
    );
}