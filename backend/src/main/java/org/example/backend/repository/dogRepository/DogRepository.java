package org.example.backend.repository.dogRepository;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DogRepository extends JpaRepository<Dog, Integer> {

    @Query("FROM Dog dog where dog.breed.id = :breed_id")
    List<Dog> findByBreed(@Param("breed_id") int breed_id);

    @Query("FROM Dog dog where dog.breed.fciGroup.id = :fci_group_id")
    List<Dog> findByFCIGroup(@Param("fci_group_id") int fci_group_id);
}
