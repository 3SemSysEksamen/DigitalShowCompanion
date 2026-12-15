package org.example.backend.repository.dogRepository;

import org.example.backend.model.DogRegistrationNumber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DogRegistrationNumberRepository extends JpaRepository<DogRegistrationNumber, Integer> {
    Optional<DogRegistrationNumber> findByRegistrationNumber(String registrationNumber);
}
