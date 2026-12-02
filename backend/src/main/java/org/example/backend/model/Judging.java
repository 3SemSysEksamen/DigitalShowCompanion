package org.example.backend.model;


import jakarta.persistence.*;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.show.DogShowing;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
public class Judging {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "judging_id")
    private int id;

    @OneToOne
    @JoinColumn(name = "dog_showing", referencedColumnName = "dog_showing_id")
    private DogShowing dogShowing;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    @ManyToOne
    @JoinColumn(name = "staff_assignment", referencedColumnName = "staff_assignment_id")
    private StaffAssignment judge;

    @OneToMany(mappedBy = "judging", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Award> awards;

    private Integer classPlacement;
    private boolean hasCk;
    private Integer sexPlacement;
    private String critique;
    private LocalDateTime judgedAt;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public DogShowing getDogShowing() {
        return dogShowing;
    }

    public void setDogShowing(DogShowing dogShowing) {
        this.dogShowing = dogShowing;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    public StaffAssignment getJudge() {
        return judge;
    }

    public void setJudge(StaffAssignment judge) {
        this.judge = judge;
    }

    public int getClassPlacement() {
        return classPlacement;
    }

    public void setClassPlacement(int classPlacement) {
        this.classPlacement = classPlacement;
    }

    public boolean isHasCk() {
        return hasCk;
    }

    public void setHasCk(boolean hasCk) {
        this.hasCk = hasCk;
    }

    public int getSexPlacement() {
        return sexPlacement;
    }

    public void setSexPlacement(int sexPlacement) {
        this.sexPlacement = sexPlacement;
    }

    public String getCritique() {
        return critique;
    }

    public void setCritique(String critique) {
        this.critique = critique;
    }

    public LocalDateTime getJudgedAt() {
        return judgedAt;
    }

    public void setJudgedAt(LocalDateTime judgedAt) {
        this.judgedAt = judgedAt;
    }

    public Set<Award> getAwards() {
        return awards;
    }

    public void setAwards(Set<Award> awards) {
        this.awards = awards;
    }
    @Override
    public String toString() {
        return "Judging{" +
                "id=" + id +
                ", dogShowing=" + dogShowing +
                ", grade=" + grade +
                ", judge=" + judge +
                ", awards=" + awards +
                ", classPlacement=" + classPlacement +
                ", hasCk=" + hasCk +
                ", sexPlacement=" + sexPlacement +
                ", critique='" + critique + '\'' +
                ", judgedAt=" + judgedAt +
                '}';
    }
}
