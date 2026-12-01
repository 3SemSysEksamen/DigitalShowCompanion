package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;

import java.util.List;

public interface FCIGroupService {
    List<FCIGroup> getFCIGroups();
    void saveFCIGroup(FCIGroup fciGroup);
}
