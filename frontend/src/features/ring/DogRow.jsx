import Badge from '../../components/Badge';
import Button from '../../components/Button';
import { formatJudgedTime } from '../../utils/time';

export default function DogRow({ dog }) {
    return (
        <li className="dog-row">
            <div className="dog-row__info">
                <span className="dog-row__cat-num">{dog.catalogueNumber ?? '---'}</span>
                <div className="dog-row__details">
                    <p className="dog-row__name">{dog.name}</p>
                    <p className="dog-row__markers">
                        {dog.grade && <Badge type={dog.grade}>{dog.grade}</Badge>}
                        {dog.hasCk && <Badge type="CK">CK</Badge>}
                        {dog.critique && <span className="marker-critique">Kritik</span>}
                    </p>
                    {dog.judgedAt && (
                        <p className="dog-row__judged text-muted">
                            Bedømt kl <time dateTime={dog.judgedAt}>{formatJudgedTime(dog.judgedAt)}</time>
                        </p>
                    )}
                </div>
            </div>
            <Button variant="outline" className="dog-row__action">Følg</Button>
        </li>
    );
}