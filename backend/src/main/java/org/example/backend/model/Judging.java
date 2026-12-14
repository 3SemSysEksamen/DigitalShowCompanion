package org.example.backend.model;


import jakarta.persistence.*;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.show.DogShowing;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Judging {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "judging_id")
    private int id;

    @OneToOne
    @JoinColumn(name = "dog_showing_id")
    private DogShowing dogShowing;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    @ManyToOne
    @JoinColumn(name = "staff_assignment_id")
    private StaffAssignment judge;

    @OneToMany(mappedBy = "judging", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Award> awards = new HashSet<>();

    private Integer classPlacement;
    private boolean hasCk;
    private Integer sexPlacement;
    @Column(length = 2000)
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

    public Integer getClassPlacement() {
        return classPlacement;
    }

    public void setClassPlacement(Integer classPlacement) {
        this.classPlacement = classPlacement;
    }

    public boolean isHasCk() {
        return hasCk;
    }

    public void setHasCk(boolean hasCk) {
        this.hasCk = hasCk;
    }

    public Integer getSexPlacement() {
        return sexPlacement;
    }

    public void setSexPlacement(Integer sexPlacement) {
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

    public void addAward(Award a) {
        awards.add(a);
        a.setJudging(this);
    }

    @Override
    public String toString() {
        return "Judging{" +
                "id=" + id +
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
