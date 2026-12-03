import Badge from './Badge';
import Button from './Button';

export default function DogSummaryRow({ dog }) {
    return (
        <article className="dog-row">
            <div className="dog-row__info">
                <span className="dog-row__cat-num">{dog.catalogueNumber}</span>
                <div>
                    <div className="dog-row__name">{dog.name}</div>
                    <div className="dog-row__markers">
                        {dog.grade && <Badge type={dog.grade}>{dog.grade}</Badge>}
                        {dog.hasCk && <Badge type="CK">CK</Badge>}
                        {dog.critique && <span className="marker-critique">Kritik</span>}
                    </div>
                </div>
            </div>
            <div className="dog-row__actions">
                <Button variant="outline" disabled={!dog.judgedAt}>
                    {dog.judgedAt ? 'Se kritik' : 'Afventer'}
                </Button>
            </div>
        </article>
    );
}