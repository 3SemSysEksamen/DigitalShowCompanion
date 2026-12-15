package org.example.backend.service.dogService;

import org.example.backend.model.Dog;
import org.example.backend.model.DogRegistrationNumber;

import java.util.List;

public interface DogRegistrationNumberService {
    void saveDogRegistrationNumber(DogRegistrationNumber dogRegistrationNumber);
    List<DogRegistrationNumber> getDogRegistrationNumbers();

    /** Hunden med dette registreringsnummer (aktuelt eller tidligere). Kaster DogNotFoundException. */
    Dog findDogByRegistrationNumber(String registrationNumber);

}
