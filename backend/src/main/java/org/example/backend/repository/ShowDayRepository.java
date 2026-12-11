package org.example.backend.repository;

import org.example.backend.model.show.ShowDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ShowDayRepository extends JpaRepository<ShowDay, Integer> {

    List<ShowDay> findByDogShow_Id(int dogShowId);

    @Query("""
        SELECT DISTINCT sd FROM JudgingBlock jb
        JOIN jb.ring r
        JOIN r.showDay sd
        WHERE jb.breed.id = :breedId
        AND sd.showDate >= :today
        ORDER BY sd.showDate
        """)
    List<ShowDay> findUpcomingShowDaysForBreed(@Param("breedId") int breedId, @Param("today") LocalDate today);

}
