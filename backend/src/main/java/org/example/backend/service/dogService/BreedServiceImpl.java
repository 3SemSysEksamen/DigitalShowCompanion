package org.example.backend.service.dogService;

import org.example.backend.exceptions.BreedNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.repository.dogRepository.BreedRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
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

    @Override
    public Breed findById(int breedId) {
        return breedRepository.findById(breedId).
                orElseThrow(() -> new BreedNotFoundException("Breed Not Found"));
    };
}
