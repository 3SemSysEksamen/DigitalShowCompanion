package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.Breed;
import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.GradeScale;
import org.example.backend.model.enums.Sex;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

@Entity
public class  JudgingBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "judging_block_id")
    private int id;

    private int sortOrder;
    private Instant plannedStart;
    private Instant actualStart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ring_id")
    private Ring ring;

    /* TODO: Er det nødvendigt med OneToMany ovre i Breed-tabellen, hvis man aldrig
         skal opsummere JudgingBlocks per Breed?
    */

    @ManyToOne
    @JoinColumn(name = "breed_id")
    private Breed breed;

    @OneToMany(mappedBy = "judgingBlock")
    List<DogShowing> dogShowingList;

    /** En blok er race + køn + klasse, fx "Beagle, hanner, juniorklasse". */
    @Enumerated(EnumType.STRING)
    private Sex sex;

    @Enumerated(EnumType.STRING)
    private DogClass dogClass;

    @Enumerated(EnumType.STRING)
    private GradeScale gradeScale;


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

    public Instant getPlannedStart() {
        return plannedStart;
    }

    public void setPlannedStart(Instant plannedStart) {
        this.plannedStart = plannedStart;
    }

    public Instant getActualStart() {
        return actualStart;
    }

    public void setActualStart(Instant actualStart) {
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

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public DogClass getDogClass() {
        return dogClass;
    }

    public void setDogClass(DogClass dogClass) {
        this.dogClass = dogClass;
    }

    public GradeScale getGradeScale() {
        return gradeScale;
    }

    public void setGradeScale(GradeScale gradeScale) {
        this.gradeScale = gradeScale;
    }

    public List<DogShowing> getDogShowingList() {
        return dogShowingList;
    }

    public void setDogShowingList(List<DogShowing> dogShowingList) {
        this.dogShowingList = dogShowingList;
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
                ", sex=" + sex +
                ", showClass=" + dogClass +
                ", gradeScale=" + gradeScale +
                '}';
    }
}
