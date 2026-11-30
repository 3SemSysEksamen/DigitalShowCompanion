package org.example.backend.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Breeder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "breeder_id")
    private int id;
    @Column(name = "breeder_name")
    private String name;
    private String adress;
    private String phone;
    private String country;

    @OneToMany(mappedBy = "breeder")
    private List<Dog> dogs;

    public Breeder() {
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

    public String getAdress() {
        return adress;
    }

    public void setAdress(String adress) {
        this.adress = adress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public List<Dog> getDogs() {
        return dogs;
    }

    public void setDogs(List<Dog> dogs) {
        this.dogs = dogs;
    }
}
