package org.example.backend.service.dogService;

import org.example.backend.model.DogRegistrationNumber;

import java.util.List;

public interface DogRegistrationNumberService {
    void saveDogRegistrationNumber(DogRegistrationNumber dogRegistrationNumber);
    List<DogRegistrationNumber> getDogRegistrationNumbers();

}
