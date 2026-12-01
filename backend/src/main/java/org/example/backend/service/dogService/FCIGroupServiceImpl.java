package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.repository.dogRepository.FCIGroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FCIGroupServiceImpl implements FCIGroupService{
    private final FCIGroupRepository fciGroupRepository;

    public FCIGroupServiceImpl(FCIGroupRepository fciGroupRepository) {
        this.fciGroupRepository = fciGroupRepository;
    }

    @Override
    public List<FCIGroup> getFCIGroups(){
        return fciGroupRepository.findAll();
    }

    @Override
    public void saveFCIGroup(FCIGroup fciGroup){
        fciGroupRepository.save(fciGroup);
    }



}
