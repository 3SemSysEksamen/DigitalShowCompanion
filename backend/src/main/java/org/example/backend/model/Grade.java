package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.DogClass;

@Entity
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_id")
    private int id;

    private String code;
    private String name;
    private DogClass dogClass;
    private String cardColor;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DogClass getGradingType() {
        return dogClass;
    }

    public void setGradingType(DogClass dogClass) {
        this.dogClass = dogClass;
    }

    public String getCardColor() {
        return cardColor;
    }

    public void setCardColor(String cardColor) {
        this.cardColor = cardColor;
    }





}
