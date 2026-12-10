package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.address.Address;

@Entity
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "venue_id")
    private int id;

    @Column(name = "venue_name")
    private String name;

    @OneToOne
    @JoinColumn(name = "address_id", unique = true)
    private Address address;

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
}
