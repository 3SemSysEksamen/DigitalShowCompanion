package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.StaffRole;

import java.util.List;

@Entity
public class StaffAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "staff_assignment_id")
    private int id;
    @ManyToOne
    @JoinColumn(referencedColumnName = "staff_id")
    private Staff staff;
    @Enumerated(EnumType.STRING)
    @Column(name = "staff_assignment_role")
    private StaffRole role;
    @OneToMany(mappedBy = "judge")
    private List<Judging> judgings;

    //TODO: ManyToOne foreign key to show_day_id
    //TODO: ManyToOne foreign key to judging_block_id

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public StaffRole getRole() {
        return role;
    }

    public void setRole(StaffRole role) {
        this.role = role;
    }


    public List<Judging> getJudgings() {
        return judgings;
    }

    public void setJudgings(List<Judging> judgings) {
        this.judgings = judgings;
    }
}
