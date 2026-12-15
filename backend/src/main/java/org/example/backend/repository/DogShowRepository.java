package org.example.backend.repository;

import org.example.backend.model.show.DogShow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DogShowRepository extends JpaRepository<DogShow, Integer> {

    List<DogShow> findAllByOrderByStartDateAsc();
    List<DogShow> findTop5ByNameContainingIgnoreCaseOrderByStartDateDesc(String name);
}
