package org.example.backend.repository.dogRepository;

import org.example.backend.model.Breed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BreedRepository extends JpaRepository<Breed, Integer> {


    @Query("FROM Breed breed where breed.fciGroup.id = :fci_group_id")
    List<Breed> findByFCIGroup(@Param("fci_group_id") int fci_group_id);
}
