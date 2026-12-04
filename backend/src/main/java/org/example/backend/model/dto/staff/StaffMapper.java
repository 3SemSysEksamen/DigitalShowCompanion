package org.example.backend.model.dto.staff;

import org.example.backend.model.Staff;
import org.example.backend.model.StaffAssignment;
import org.springframework.stereotype.Component;

@Component
public class StaffMapper {
    public JudgeDTO toJudgeDTO(Staff staff) {
        return new JudgeDTO(staff.getStaffName());
    }

    public JudgeDTO toJudgeDTO(StaffAssignment assignment) {
        return toJudgeDTO(assignment.getStaff());
    }
}