package org.example.backend.service.dogService;

import org.example.backend.model.Breeder;

import java.util.List;

public interface BreederService {
    void saveBreeder(Breeder breeder);
    List<Breeder> findAllBreeders();
}
