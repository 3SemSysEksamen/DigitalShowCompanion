package org.example.backend.model;
import jakarta.persistence.*;
import org.example.backend.model.enums.AwardType;


@Entity
public class Award {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "award_id")
    private int id;

    @Enumerated(EnumType.STRING)
    private AwardType awardType;

    @ManyToOne
    @JoinColumn(name = "judging", referencedColumnName = "judging_id")
    private Judging judging;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public AwardType getAwardType() {
        return awardType;
    }

    public void setAwardType(AwardType awardType) {
        this.awardType = awardType;
    }

    public Judging getJudging() {
        return judging;
    }

    public void setJudging(Judging judging) {
        this.judging = judging;
    }

    @Override
    public String toString() {
        return "Award{" +
                "id=" + id +
                ", awardType=" + awardType +
                ", judging=" + judging +
                '}';
    }
}
