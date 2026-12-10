package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.address.Address;

import java.util.List;

@Entity
public class Breeder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "breeder_id")
    private int id;
    @Column(name = "breeder_name")
    private String name;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id")
    private Address address;
    private String phone;
    private String link;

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

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public List<Dog> getDogs() {
        return dogs;
    }

    public void setDogs(List<Dog> dogs) {
        this.dogs = dogs;
    }
}
