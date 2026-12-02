package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.StaffRole;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.ShowDay;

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

    @ManyToOne
    @JoinColumn(referencedColumnName = "show_day_id")
    private ShowDay showDay;

    @ManyToOne
    @JoinColumn(referencedColumnName = "judging_block_id")
    private JudgingBlock judgingBlock;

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

    public ShowDay getShowDayId() {
        return showDay;
    }

    public void setShowDayId(ShowDay showDayId) {
        this.showDay = showDayId;
    }

    public JudgingBlock getJudgingBlock() {
        return judgingBlock;
    }

    public void setJudgingBlock(JudgingBlock judgingBlockId) {
        this.judgingBlock = judgingBlockId;
    }
}
