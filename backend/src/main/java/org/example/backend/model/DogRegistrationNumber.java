package org.example.backend.model;

import jakarta.persistence.*;

@Entity
public class DogRegistrationNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dog_reg_id")
    private int id;
    @Column(unique = true)
    private String registrationNumber;
    private String country;
    private boolean isCurrent;
    @ManyToOne
    @JoinColumn(name = "dog", referencedColumnName = "dog_id")
    private Dog dog;

    public DogRegistrationNumber() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public boolean isCurrent() {
        return isCurrent;
    }

    public void setCurrent(boolean current) {
        isCurrent = current;
    }

    public Dog getDog() {
        return dog;
    }

    public void setDog(Dog dog) {
        this.dog = dog;
    }
}
