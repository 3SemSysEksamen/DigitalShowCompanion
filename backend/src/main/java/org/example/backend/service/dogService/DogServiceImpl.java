package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.FCIGroup;
import org.example.backend.repository.dogRepository.DogRepository;

import java.util.List;

public class DogServiceImpl implements DogService{
    private final DogRepository dogRepository;

    public DogServiceImpl(DogRepository dogRepository) {
        this.dogRepository = dogRepository;
    }

    @Override
    public void saveDog(Dog dog){
        dogRepository.save(dog);
    }

    @Override
    public List<Dog> findAllDogs(){
        return dogRepository.findAll();
    }

    @Override
    public List<Dog> findDogsByBreed(Breed breed){
        return dogRepository.findByBreed(breed.getId());
    }
    @Override
    public List<Dog> findDogsByFCIGroup(FCIGroup fciGroup){
        return dogRepository.findByFCIGroup(fciGroup.getId());
    }
}
