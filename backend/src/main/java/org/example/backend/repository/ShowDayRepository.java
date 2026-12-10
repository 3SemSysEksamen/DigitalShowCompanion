package org.example.backend.repository;

import org.example.backend.model.show.ShowDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowDayRepository extends JpaRepository<ShowDay, Integer> {

    List<ShowDay> findByDogShow_Id(int dogShowId);

}
