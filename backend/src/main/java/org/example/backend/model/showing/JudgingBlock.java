package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.Breed;
import org.hibernate.dialect.pagination.FetchLimitHandler;

import java.time.LocalTime;

@Entity
public class JudgingBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "judging_block_id")
    private int id;

    private int sortOrder;
    private LocalTime plannedStart;
    private LocalTime actualStart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ring", referencedColumnName = "ring_id")
    private Ring ring;

    /* TODO: Er det nødvendigt med OneToMany ovre i Breed-tabellen, hvis man aldrig
         skal opsummere JudgingBlocks per Breed?
    */

    @ManyToOne
    @JoinColumn(name = "breed", referencedColumnName = "breed_id")
    private Breed breed;

    // TODO: Show Class - kun relation fra JudgingBlock til ShowClass
    @ManyToOne
    @JoinColumn(name = "show_class", referencedColumnName = "show_class_id")
    private ShowClass showClass;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public LocalTime getPlannedStart() {
        return plannedStart;
    }

    public void setPlannedStart(LocalTime plannedStart) {
        this.plannedStart = plannedStart;
    }

    public LocalTime getActualStart() {
        return actualStart;
    }

    public void setActualStart(LocalTime actualStart) {
        this.actualStart = actualStart;
    }

    public Ring getRing() {
        return ring;
    }

    public void setRing(Ring ring) {
        this.ring = ring;
    }

    public Breed getBreed() {
        return breed;
    }

    public void setBreed(Breed breed) {
        this.breed = breed;
    }

    public ShowClass getShowClass() {
        return showClass;
    }

    public void setShowClass(ShowClass showClass) {
        this.showClass = showClass;
    }

    @Override
    public String toString() {
        return "JudgingBlock{" +
                "id=" + id +
                ", sortOrder=" + sortOrder +
                ", plannedStart=" + plannedStart +
                ", actualStart=" + actualStart +
                ", ring=" + ring +
                ", breed=" + breed +
                ", showClass=" + showClass +
                '}';
    }
}
