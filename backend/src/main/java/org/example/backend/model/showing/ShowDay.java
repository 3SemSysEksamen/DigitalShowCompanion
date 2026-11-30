package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Set;

@Entity
public class ShowDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_day_id")
    private int id;

    private LocalDate showDate;
    private String description;

    @ManyToOne
    @JoinColumn(name = "dog_show", referencedColumnName = "dog_show_id")
    private DogShow dogShow;

    @OneToMany(mappedBy = "show_day", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Ring> rings;










}
