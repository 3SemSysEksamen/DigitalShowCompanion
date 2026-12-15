package org.example.backend.repository;

import org.example.backend.model.show.Entry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntryRepository extends JpaRepository<Entry, Integer> {

    List<Entry> findByDog_IdAndShowDay_Id(int dogId, int showDayId);
    List<Entry> findByShowDay_IdOrderByIdAsc(int showDayId);
    List<Entry> findByShowDay_IdAndDog_Breed_Id(int showDayId, int breedId);
    List<Entry> findTop10ByShowDay_IdAndDog_NameContainingIgnoreCase(int showDayId, String name);



}
