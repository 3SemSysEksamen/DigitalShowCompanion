package org.example.backend.repository;

import org.example.backend.model.StaffAssignment;
import org.example.backend.model.enums.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StaffAssignmentRepository extends JpaRepository<StaffAssignment, Integer> {
    List<StaffAssignment> findByJudgingBlock_Ring_IdAndRole(int ringId, StaffRole role);
    Optional<StaffAssignment> findFirstByJudgingBlock_IdAndRoleOrderByIdAsc(int judgingBlockId, StaffRole role);

    @Query("""
    SELECT sa FROM StaffAssignment sa
    WHERE sa.role = :role
      AND (sa.judgingBlock.ring.id = :ringId
           OR (sa.judgingBlock IS NULL AND sa.showDay.id = :showDayId))
""")
    List<StaffAssignment> findJudgesForRing(@Param("ringId") int ringId,
                                            @Param("showDayId") int showDayId,
                                            @Param("role") StaffRole role);

}
