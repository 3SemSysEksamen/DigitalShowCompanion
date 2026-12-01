package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.repository.dogRepository.BreedRepository;

import java.util.List;

public class BreedServiceImpl implements BreedService{
    private final BreedRepository breedRepository;

    public BreedServiceImpl(BreedRepository breedRepository) {
        this.breedRepository = breedRepository;
    }

    @Override
    public void saveBreed(Breed breed){
        breedRepository.save(breed);
    }
    @Override
    public List<Breed> findAllBreeds(){
        return breedRepository.findAll();
    }
    @Override
    public List<Breed> findBreedsInFCIGroup(FCIGroup fciGroup){
        return breedRepository.findByFCIGroup(fciGroup.getId());
    }
}
