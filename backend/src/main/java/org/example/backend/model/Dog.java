package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.Sex;

import java.time.LocalDate;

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
    private Byte[] picture;
    @ManyToOne
    @JoinColumn(name = "breed", referencedColumnName = "breed_id")
    private Breed breed;
}
