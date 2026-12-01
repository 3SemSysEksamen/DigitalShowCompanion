package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.showing.JudgingBlock;

import java.util.List;
import java.util.Set;

@Entity
public class Breed {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "breed_id")
    private int id;
    @Column(name = "breed_name")
    private String name;
    @Lob
    @Column(name = "breed_picture")
    private Byte[] picture;
    @ManyToOne
    @JoinColumn(name = "fciGroup", referencedColumnName = "fci_group_id")
    private FCIGroup fciGroup;
    @OneToMany(mappedBy = "breed", cascade = CascadeType.ALL)
    private List<Dog> dogs;

    @OneToMany(mappedBy = "breed")
    private Set<JudgingBlock> judgingBlocks;

    public Breed() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Byte[] getPicture() {
        return picture;
    }

    public void setPicture(Byte[] picture) {
        this.picture = picture;
    }

    public FCIGroup getFciGroup() {
        return fciGroup;
    }

    public void setFciGroup(FCIGroup fciGroup) {
        this.fciGroup = fciGroup;
    }

    public List<Dog> getDogs() {
        return dogs;
    }

    public void setDogs(List<Dog> dogs) {
        this.dogs = dogs;
    }
}
