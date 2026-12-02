package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.Sex;
import org.example.backend.model.show.Entry;

import java.time.LocalDate;
import java.util.List;

@Entity
public class Dog {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dog_id")
    private int id;
    @Column(name= "dog_name")
    private String name;
    private String nickname;
    private LocalDate birthDate;
    @Enumerated(EnumType.STRING)
    private Sex sex;
    private String color;
    @Lob
    @Column(name = "dog_picture")
    private byte[] picture;
    @ManyToOne
    @JoinColumn(name = "breed", referencedColumnName = "breed_id")
    private Breed breed;
    @OneToMany(mappedBy = "dog")
    private List<DogRegistrationNumber> dogRegistrationNumbers;
    @ManyToOne
    @JoinColumn(name = "breeder", referencedColumnName = "breeder_id")
    private Breeder breeder;
    @OneToMany(mappedBy ="dog")
    List<Entry> entryList;

    public Dog() {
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public byte[] getPicture() {
        return picture;
    }

    public void setPicture(byte[] picture) {
        this.picture = picture;
    }

    public Breed getBreed() {
        return breed;
    }

    public void setBreed(Breed breed) {
        this.breed = breed;
    }

    public List<DogRegistrationNumber> getDogRegistrationNumber() {
        return dogRegistrationNumbers;
    }

    public void setDogRegistrationNumber(List<DogRegistrationNumber> dogRegistrationNumber) {
        this.dogRegistrationNumbers = dogRegistrationNumber;
    }

    public Breeder getBreeder() {
        return breeder;
    }

    public void setBreeder(Breeder breeder) {
        this.breeder = breeder;
    }

    public List<DogRegistrationNumber> getDogRegistrationNumbers() {
        return dogRegistrationNumbers;
    }

    public void setDogRegistrationNumbers(List<DogRegistrationNumber> dogRegistrationNumbers) {
        this.dogRegistrationNumbers = dogRegistrationNumbers;
    }

    public List<Entry> getEntryList() {
        return entryList;
    }

    public void setEntryList(List<Entry> entryList) {
        this.entryList = entryList;
    }

    public String getCurrentRegistrationNumber(){
        for (DogRegistrationNumber reg: dogRegistrationNumbers){
            if(reg.isCurrent()){
                return reg.getRegistrationNumber();
            }
        }
        return "no registration number";
    }
}
