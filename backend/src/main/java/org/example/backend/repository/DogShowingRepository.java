package org.example.backend.repository;

import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.DogShowing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DogShowingRepository extends JpaRepository<DogShowing, Integer> {
    List<DogShowing> findByJudgingBlockRing_Id(int ringId);

    List<DogShowing> findByJudgingBlock_Id(int judgingBlockId);

    List<DogShowing> findByEntry_Id(int entryId);
}
