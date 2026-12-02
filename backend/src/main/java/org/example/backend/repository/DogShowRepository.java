package org.example.backend.repository;

import org.example.backend.model.show.DogShow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DogShowRepository extends JpaRepository<DogShow, Integer> {

}
