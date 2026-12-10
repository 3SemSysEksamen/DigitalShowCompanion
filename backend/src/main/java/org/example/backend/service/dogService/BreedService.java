package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;

import java.util.List;

public interface BreedService {
    void saveBreed(Breed breed);
    List<Breed> findAllBreeds();
    List<Breed> findBreedsInFCIGroup(FCIGroup fciGroup);

    Breed findById(int breedId);
}
