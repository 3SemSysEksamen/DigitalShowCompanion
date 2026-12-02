package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.Dog;
import org.example.backend.model.enums.DogClass;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private int id;

    @Column(unique = true)
    private int entryNumber;
    @Column(unique = true)
    private int catalogueNumber;
    private LocalDateTime registeredAtDateTime;

    @Enumerated(EnumType.STRING)
    private DogClass dogClass;

    @ManyToOne
    @JoinColumn(name = "show_day", referencedColumnName = "show_day_id")
    private ShowDay showDay;

    @ManyToOne
    @JoinColumn(name = "dog", referencedColumnName = "dog_id")
    private Dog dog;

    @OneToMany(mappedBy =  "entry", cascade =  CascadeType.ALL, orphanRemoval = true)
    private Set<DogShowing> dogShowings = new HashSet<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEntryNumber() {
        return entryNumber;
    }

    public void setEntryNumber(int entryNumber) {
        this.entryNumber = entryNumber;
    }

    public int getCatalogueNumber() {
        return catalogueNumber;
    }

    public void setCatalogueNumber(int catalogueNumber) {
        this.catalogueNumber = catalogueNumber;
    }

    public LocalDateTime getRegisteredAtDateTime() {
        return registeredAtDateTime;
    }

    public void setRegisteredAtDateTime(LocalDateTime registeredAtDateTime) {
        this.registeredAtDateTime = registeredAtDateTime;
    }

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDay) {
        this.showDay = showDay;
    }

    public Dog getDog() {
        return dog;
    }

    public void setDog(Dog dog) {
        this.dog = dog;
    }

    public DogClass getDogClass() {
        return dogClass;
    }

    public void setDogClass(DogClass dogClass) {
        this.dogClass = dogClass;
    }

    public Set<DogShowing> getDogShowings() {
        return dogShowings;
    }

    public void setDogShowings(Set<DogShowing> dogShowings) {
        this.dogShowings = dogShowings;
    }

    @Override
    public String toString() {
        return "Entry{" +
                "id=" + id +
                ", entryNumber=" + entryNumber +
                ", catalogueNumber=" + catalogueNumber +
                ", registeredAtDateTime=" + registeredAtDateTime +
                ", showDay=" + showDay +
                ", dog=" + dog +
                ", dogClass=" + dogClass +
                '}';
    }
}
