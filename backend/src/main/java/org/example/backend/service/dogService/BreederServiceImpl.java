package org.example.backend.service.dogService;

import org.example.backend.model.Breeder;
import org.example.backend.repository.dogRepository.BreederRepository;

import java.util.List;

public class BreederServiceImpl implements BreederService{
    private final BreederRepository breederRepository;

    public BreederServiceImpl(BreederRepository breederRepository) {
        this.breederRepository = breederRepository;
    }

    @Override
    public void saveBreeder(Breeder breeder){
        breederRepository.save(breeder);
    }
    @Override
    public List<Breeder> findAllBreeders(){
        return breederRepository.findAll();
    }


}
