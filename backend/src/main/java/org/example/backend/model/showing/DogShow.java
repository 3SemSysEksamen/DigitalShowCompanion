package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.enums.ShowType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DogShow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String venue;
    private LocalDate startDate;
    private LocalDate endDate;
    private ShowType showType;

    @OneToMany(mappedBy = "dog_show", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShowDay> showDay = new ArrayList<>();








}
