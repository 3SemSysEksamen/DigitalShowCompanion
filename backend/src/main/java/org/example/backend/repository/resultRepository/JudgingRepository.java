package org.example.backend.repository.resultRepository;

import org.example.backend.model.Judging;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JudgingRepository extends JpaRepository<Judging, Integer> {
    Optional<Judging> findByDogShowing_Id(int dogShowingId);
    List<Judging> findByDogShowing_Entry_ShowDay_IdOrderByIdAsc(int showDayId);


}
