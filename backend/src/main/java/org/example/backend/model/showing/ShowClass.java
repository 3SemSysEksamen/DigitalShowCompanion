package org.example.backend.model.showing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ShowClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // TODO: unique?
    private String code;
    private String name;
    private int minAgeMonths;
    private int maxAgeMonths;
    // TODO: Husk GradingType - modelleres med ENUM?
}
