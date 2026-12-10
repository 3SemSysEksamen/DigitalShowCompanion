package org.example.backend.service.dogService;

import org.example.backend.exceptions.DogNotFoundException;
import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.dogDTO.DogDTO;
import org.example.backend.model.dto.dogDTO.DogMapper;
import org.example.backend.repository.dogRepository.DogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DogServiceImpl implements DogService{
    private final DogRepository dogRepository;
    private final DogMapper dogMapper;

    public DogServiceImpl(DogRepository dogRepository, DogMapper dogMapper) {
        this.dogRepository = dogRepository;
        this.dogMapper = dogMapper;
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

    @Override
    public DogDTO getDogById(int showDayId, int dogId) throws DogNotFoundException{
        Optional<Dog> foundDogOptional = dogRepository.findById(dogId);
        Dog foundDog;
        if(foundDogOptional.isPresent()){
            foundDog = foundDogOptional.get();
        }else{
            throw new DogNotFoundException("Dog not found.");
        }
        return dogMapper.dogToDTO(showDayId, foundDog);
    }

    @Override
    public Dog getDogEntityById(int id) {
        return dogRepository.findById(id)
                .orElseThrow(() -> new DogNotFoundException("Dog not found."));
    }


}
