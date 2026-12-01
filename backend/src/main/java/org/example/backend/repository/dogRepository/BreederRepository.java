package org.example.backend.repository.dogRepository;

import org.example.backend.model.Breeder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BreederRepository extends JpaRepository<Breeder, Integer> {
}
