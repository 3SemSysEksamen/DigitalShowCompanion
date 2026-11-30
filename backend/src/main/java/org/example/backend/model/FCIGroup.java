package org.example.backend.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.hibernate.mapping.QualifiedColumnName;

import java.util.List;

@Entity
public class FCIGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fci_group_id")
    private int id;
    private int fciGroupNumber;
    @Column(name = "fci_group_name")
    private String name;
    @OneToMany(mappedBy = "fciGroup", cascade = CascadeType.ALL)
    private List<Breed> breeds;


    public FCIGroup() {
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFciGroupNumber() {
        return fciGroupNumber;
    }

    public void setFciGroupNumber(int fciGroupNumber) {
        this.fciGroupNumber = fciGroupNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Breed> getBreeds() {
        return breeds;
    }

    public void setBreeds(List<Breed> breeds) {
        this.breeds = breeds;
    }
}
