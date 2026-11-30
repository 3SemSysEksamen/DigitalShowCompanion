package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.Type;

@Entity
public class Facility {
    @Id
    @Column(name = "facility_id")
    private int facilityId;
    @Enumerated(EnumType.STRING)
    private Type type;

}