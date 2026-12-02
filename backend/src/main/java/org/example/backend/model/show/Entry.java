package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.Dog;
import org.example.backend.model.enums.DogClass;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"show_day", "catalogue_number"}),
        @UniqueConstraint(columnNames = {"show_day", "dog"})
})

@Entity
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private int id;

    private Integer entryNumber;

    @Column(name = "catalogue_number")
    private Integer catalogueNumber;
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

    public Integer getEntryNumber() {
        return entryNumber;
    }

    public void setEntryNumber(Integer entryNumber) {
        this.entryNumber = entryNumber;
    }

    public Integer getCatalogueNumber() {
        return catalogueNumber;
    }

    public void setCatalogueNumber(Integer catalogueNumber) {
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
