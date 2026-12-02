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
    @JoinColumn(name = "staff", referencedColumnName = "staff_id")
    private Staff staff;
    @Enumerated(EnumType.STRING)
    @Column(name = "staff_assignment_role")
    private StaffRole role;
    @OneToMany(mappedBy = "judge")
    private List<Judging> judgings;

    @ManyToOne
    @JoinColumn(name = "show_day", referencedColumnName = "show_day_id")
    private ShowDay showDay;

    @ManyToOne
    @JoinColumn(name = "judging_block", referencedColumnName = "judging_block_id")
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

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDay) {
        this.showDay = showDay;
    }

    public JudgingBlock getJudgingBlock() {
        return judgingBlock;
    }

    public void setJudgingBlock(JudgingBlock judgingBlockId) {
        this.judgingBlock = judgingBlockId;
    }
}
