package org.example.backend.model.showing;

import jakarta.persistence.*;
import org.example.backend.model.Breed;

import java.time.LocalTime;

@Entity
public class JudgingBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "judging_block_id")
    private int id;

    private int sortOrder;
    private LocalTime plannedStart;
    private LocalTime actualStart;

    @ManyToOne
    @JoinColumn(name = "ring", referencedColumnName = "ring_id")
    private Ring ring;


    private Breed breed;


}
