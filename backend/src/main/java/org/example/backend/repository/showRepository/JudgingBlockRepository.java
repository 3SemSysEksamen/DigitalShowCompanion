package org.example.backend.repository.showRepository;

import org.example.backend.model.Dog;
import org.example.backend.model.dto.showDTO.JudgingBlockDTO;
import org.example.backend.model.show.JudgingBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JudgingBlockRepository extends JpaRepository<JudgingBlock, Integer> {

    List<JudgingBlock> findByRing_IdOrderBySortOrder(int ringId);
    List<JudgingBlock> findByRing_ShowDay_Id(int showDayId);

}
