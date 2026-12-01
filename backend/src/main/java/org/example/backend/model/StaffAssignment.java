package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.StaffRole;

import java.util.List;

@Entity
public class StaffAssignment {
    @Id
    @Column(name = "staff_assignment_id")
    private int id;
    @ManyToOne
    @JoinColumn(referencedColumnName = "staff_id")
    private Staff staffId;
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

    public Staff getStaffId() {
        return staffId;
    }

    public void setStaffId(Staff staffId) {
        this.staffId = staffId;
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
