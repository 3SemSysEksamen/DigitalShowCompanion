package org.example.backend.model.address;

import jakarta.persistence.*;

@Entity
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")
    private int id;

    @Column(name = "street_name", nullable = false, length = 100)
    private String streetName;

    @Column(name = "house_number", nullable = false, length = 10)
    private String houseNumber;

    @Column(length = 5)
    private String floor;

    @Column(length = 10)
    private String door;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_code", referencedColumnName = "country_code")
    @JoinColumn(name = "postal_code",  referencedColumnName = "postal_code")
    private PostalCode postalCode;

    protected Address() {}

    public Address(String streetName, String houseNumber, String floor, String door, PostalCode postalCode) {
        this.streetName = streetName;
        this.houseNumber = houseNumber;
        this.floor = floor;
        this.door = door;
        this.postalCode = postalCode;
    }

    public int getId() {
        return id;
    }

    public String getStreetName() {
        return streetName;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public String getFloor() {
        return floor;
    }

    public String getDoor() {
        return door;
    }

    public PostalCode getPostalCode() {
        return postalCode;
    }
}
