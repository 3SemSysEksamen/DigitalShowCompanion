package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.Judging;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class DogShowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dog_showing_id")
    private int id;

    private boolean absent;
    private LocalTime plannedEntrance;
    private LocalTime actualEntrance;

    @ManyToOne
    @JoinColumn(name = "judging_block", referencedColumnName = "judging_block_id")
    private JudgingBlock judgingBlock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry", referencedColumnName = "entry_id")
    private Entry entry;

    // TODO: Tjek relation til judging
    @OneToOne(mappedBy = "dogShowing")
    private Judging judging;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isAbsent() {
        return absent;
    }

    public void setAbsent(boolean absent) {
        this.absent = absent;
    }

    public LocalTime getPlannedEntrance() {
        return plannedEntrance;
    }

    public void setPlannedEntrance(LocalTime plannedEntrance) {
        this.plannedEntrance = plannedEntrance;
    }

    public LocalTime getActualEntrance() {
        return actualEntrance;
    }

    public void setActualEntrance(LocalTime actualEntrance) {
        this.actualEntrance = actualEntrance;
    }

    public JudgingBlock getJudgingBlock() {
        return judgingBlock;
    }

    public void setJudgingBlock(JudgingBlock judgingBlock) {
        this.judgingBlock = judgingBlock;
    }

    public Entry getEntry() {
        return entry;
    }

    public void setEntry(Entry entry) {
        this.entry = entry;
    }

    public Judging getJudging() {
        return judging;
    }

    public void setJudging(Judging judging) {
        this.judging = judging;
    }

    @Override
    public String toString() {
        return "DogShowing{" +
                "id=" + id +
                ", absent=" + absent +
                ", plannedEntrance=" + plannedEntrance +
                ", actualEntrance=" + actualEntrance +
                ", judgingBlock=" + judgingBlock +
                ", entry=" + entry +
                ", judging=" + judging +
                '}';
    }
}
