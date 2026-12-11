package org.example.backend.repository.dogRepository;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BreedRepository extends JpaRepository<Breed, Integer> {


    @Query("FROM Breed breed where breed.fciGroup.id = :fci_group_id")
    List<Breed> findByFCIGroup(@Param("fci_group_id") int fci_group_id);

    @Query("""
        SELECT DISTINCT jb.breed FROM JudgingBlock jb
        WHERE jb.ring.showDay.id = :showDayId
        AND LOWER(jb.breed.name) LIKE LOWER(CONCAT('%', :q, '%'))
        """)
    List<Breed> searchBreedsOnShowDay(@Param("showDayId") int showDayId, @Param("q") String q);

    @Query("""
        SELECT DISTINCT jb.breed.fciGroup FROM JudgingBlock jb
        WHERE jb.ring.showDay.id = :showDayId
        AND LOWER(jb.breed.fciGroup.name) LIKE LOWER(CONCAT('%', :q, '%'))
        """)
    List<FCIGroup> searchGroupsOnShowDay(@Param("showDayId") int showDayId, @Param("q") String q);

    List<Breed> findTop5ByNameContainingIgnoreCase(String name);
}
