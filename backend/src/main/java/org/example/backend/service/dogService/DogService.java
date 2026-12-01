package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.FCIGroup;

import java.util.List;

public interface DogService {
    void saveDog(Dog dog);
    List<Dog> findAllDogs();
    List<Dog> findDogsByBreed(Breed breed);
    List<Dog> findDogsByFCIGroup(FCIGroup fciGroup);

}
