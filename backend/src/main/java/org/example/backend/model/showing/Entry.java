package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.Dog;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private int id;

    private int entryNumber;
    private int catalogueNumber;
    private LocalDateTime registreredAtDateTime;

    @ManyToOne
    @JoinColumn(name = "show_day", referencedColumnName = "show_day_id")
    private ShowDay showDay;

    @ManyToOne
    @JoinColumn(name = "dog", referencedColumnName = "dog_id")
    private Dog dog;

    @ManyToOne
    @JoinColumn(name = "show_class", referencedColumnName = "show_class_id")
    private ShowClass showClass;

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

    public LocalDateTime getRegistreredAtDateTime() {
        return registreredAtDateTime;
    }

    public void setRegistreredAtDateTime(LocalDateTime registreredAtDateTime) {
        this.registreredAtDateTime = registreredAtDateTime;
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

    public ShowClass getShowClass() {
        return showClass;
    }

    public void setShowClass(ShowClass showClass) {
        this.showClass = showClass;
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
                ", registreredAtDateTime=" + registreredAtDateTime +
                ", showDay=" + showDay +
                ", dog=" + dog +
                ", showClass=" + showClass +
                ", dogShowings=" + dogShowings +
                '}';
    }
}
