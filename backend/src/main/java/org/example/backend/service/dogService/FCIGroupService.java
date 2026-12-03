package org.example.backend.service.dogService;

import org.example.backend.model.Breed;
import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;

import java.util.List;

public interface FCIGroupService {
    List<FCIGroup> getFCIGroups();
    void saveFCIGroup(FCIGroup fciGroup);
    List<Breed> getBreedsInGroup(int fciGroupId);
    List<GroupViewDTO> getCatalogueForShowDay(int showDayId);
}
