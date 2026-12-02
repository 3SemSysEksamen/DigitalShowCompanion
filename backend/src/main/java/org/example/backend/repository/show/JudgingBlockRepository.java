package org.example.backend.repository.show;

import org.example.backend.model.show.JudgingBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JudgingBlockRepository extends JpaRepository<JudgingBlock, Integer> {
    List<JudgingBlock> findByRing_ShowDay_Id(int showDayId);
}