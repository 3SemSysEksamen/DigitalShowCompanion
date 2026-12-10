package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.dogDTO.DogDTO;

import java.util.List;

public interface DogService {
    void saveDog(Dog dog);
    List<Dog> findAllDogs();
    List<Dog> findDogsByBreed(Breed breed);
    List<Dog> findDogsByFCIGroup(FCIGroup fciGroup);
    DogDTO getDogById(int showDayId, int dogId);
    Dog getDogEntityById(int id);

}
