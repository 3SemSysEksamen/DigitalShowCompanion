package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.Role;

@Entity
public class StaffAssignment {
    @Id
    @Column(name = "staff_assignment_id")
    private int id;
    @ManyToOne
    @JoinColumn(referencedColumnName = "staff_id")
    private Staff staffId;
    @Enumerated(EnumType.STRING)
    private Role role;

    //TODO: ManyToOne foreign key to show_day_id
    //TODO: ManyToOne foreign key to judging_block_id
}
