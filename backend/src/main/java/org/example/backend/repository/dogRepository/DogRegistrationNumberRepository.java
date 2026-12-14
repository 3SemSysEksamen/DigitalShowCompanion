package org.example.backend.repository.dogRepository;

import org.example.backend.model.DogRegistrationNumber;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DogRegistrationNumberRepository extends JpaRepository<DogRegistrationNumber, Integer> {
}
