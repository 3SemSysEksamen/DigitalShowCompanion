package org.example.backend.service.showService;

import org.example.backend.model.StaffAssignment;

import java.util.Optional;

public interface StaffAssignmentService {
    /** Blokkens dommer (rolle dommer). Har blokken flere, vælges den med lavest id, som i demo-SQL'en. */
    Optional<StaffAssignment> findJudgeForBlock(int judgingBlockId);
}
