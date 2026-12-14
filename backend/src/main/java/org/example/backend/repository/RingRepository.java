package org.example.backend.repository;

import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RingRepository extends JpaRepository<Ring, Integer> {

    List<Ring> findByShowDay_Id(int showDayId);
    List<Ring> findTop5ByShowDay_IdAndRingNameContainingIgnoreCase(int showDayId, String ringName);
}
