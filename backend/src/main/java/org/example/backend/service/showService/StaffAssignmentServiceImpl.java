package org.example.backend.service.showService;

import org.example.backend.model.StaffAssignment;
import org.example.backend.model.enums.StaffRole;
import org.example.backend.repository.StaffAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class StaffAssignmentServiceImpl implements StaffAssignmentService {
    private final StaffAssignmentRepository staffAssignmentRepository;

    public StaffAssignmentServiceImpl(StaffAssignmentRepository staffAssignmentRepository) {
        this.staffAssignmentRepository = staffAssignmentRepository;
    }

    @Override
    public Optional<StaffAssignment> findJudgeForBlock(int judgingBlockId) {
        return staffAssignmentRepository.findFirstByJudgingBlock_IdAndRoleOrderByIdAsc(judgingBlockId, StaffRole.dommer);
    }
}
