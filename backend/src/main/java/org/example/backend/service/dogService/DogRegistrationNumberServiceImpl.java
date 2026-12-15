package org.example.backend.service.dogService;

import org.example.backend.exceptions.DogNotFoundException;
import org.example.backend.model.Dog;
import org.example.backend.model.DogRegistrationNumber;
import org.example.backend.repository.dogRepository.DogRegistrationNumberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DogRegistrationNumberServiceImpl implements DogRegistrationNumberService{
    private final DogRegistrationNumberRepository dogRegistrationNumberRepository;

    public DogRegistrationNumberServiceImpl(DogRegistrationNumberRepository dogRegistrationNumberRepository) {
        this.dogRegistrationNumberRepository = dogRegistrationNumberRepository;
    }

    @Override
    public void saveDogRegistrationNumber(DogRegistrationNumber dogRegistrationNumber){
        dogRegistrationNumberRepository.save(dogRegistrationNumber);
    }

    @Override
    public List<DogRegistrationNumber> getDogRegistrationNumbers(){
        return dogRegistrationNumberRepository.findAll();
    }

    @Override
    public Dog findDogByRegistrationNumber(String registrationNumber) {
        return dogRegistrationNumberRepository.findByRegistrationNumber(registrationNumber.trim())
                .map(DogRegistrationNumber::getDog)
                .orElseThrow(() -> new DogNotFoundException(registrationNumber));
    }
}
