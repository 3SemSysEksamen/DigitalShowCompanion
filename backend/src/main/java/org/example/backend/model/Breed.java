package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.show.JudgingBlock;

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

    /** FCI-standardnummer, fx "342". "Non-FCI" for racer, DKK anerkender uden FCI-standard. */
    @Column(name = "fci_number", length = 10)
    private String fciNumber;

    @Column(name = "english_name")
    private String englishName;

    @Column(name = "breed_image_path")
    private String imagePath;

    /** Op til fire sætninger om racen, sammenfattet fra koebhund.dk. */
    @Column(name = "breed_description", length = 1000)
    private String breedDescription;

    /** Racens side på koebhund.dk. */
    @Column(name = "breed_link")
    private String link;
    
    @ManyToOne
    @JoinColumn(name = "fci_group_id")
    private FCIGroup fciGroup;
    @OneToMany(mappedBy = "breed")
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

    public String getFciNumber() {
        return fciNumber;
    }

    public void setFciNumber(String fciNumber) {
        this.fciNumber = fciNumber;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getBreedDescription() {
        return breedDescription;
    }

    public void setBreedDescription(String breedDescription) {
        this.breedDescription = breedDescription;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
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
