package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.enums.DogClass;

import java.util.HashSet;
import java.util.Set;

@Entity
public class ShowClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_class_id")
    private int id;

    // TODO: unique?
    private String code;
    private String name;
    private int minAgeMonths;
    private int maxAgeMonths;
    // TODO: Husk DogClass - Johan retter
    private DogClass dogClass;

    @OneToMany(mappedBy =  "showClass")
    private Set<JudgingBlock> judgingBlocks = new HashSet<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMinAgeMonths() {
        return minAgeMonths;
    }

    public void setMinAgeMonths(int minAgeMonths) {
        this.minAgeMonths = minAgeMonths;
    }

    public int getMaxAgeMonths() {
        return maxAgeMonths;
    }

    public void setMaxAgeMonths(int maxAgeMonths) {
        this.maxAgeMonths = maxAgeMonths;
    }

    public DogClass getDogClass() {
        return dogClass;
    }

    public void setDogClass(DogClass dogClass) {
        this.dogClass = dogClass;
    }

    public Set<JudgingBlock> getJudgingBlocks() {
        return judgingBlocks;
    }

    public void setJudgingBlocks(Set<JudgingBlock> judgingBlocks) {
        this.judgingBlocks = judgingBlocks;
    }

    @Override
    public String toString() {
        return "ShowClass{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", minAgeMonths=" + minAgeMonths +
                ", maxAgeMonths=" + maxAgeMonths +
                ", dogClass=" + dogClass +
                ", judgingBlocks=" + judgingBlocks +
                '}';
    }
}
