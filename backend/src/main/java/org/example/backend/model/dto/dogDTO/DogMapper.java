package org.example.backend.model.dto.dogDTO;

import org.example.backend.model.Dog;
import org.example.backend.model.dto.breederDTO.BreederMapper;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingMapper;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupMapper;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;
import org.example.backend.model.dto.judgingDTO.JudgingMapper;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DogMapper {
    private final DogFCIGroupMapper fciGroupMapper;
    private final BreederMapper breederMapper;
    private final JudgingMapper judgingMapper;
    private final DogShowingMapper dogShowingMapper;
    @Value("${app.images.base-url:}")
    private String imageBaseUrl;



    public DogMapper(DogFCIGroupMapper fciGroupMapper, BreederMapper breederMapper, JudgingMapper judgingMapper, DogShowingMapper dogShowingMapper) {
        this.fciGroupMapper = fciGroupMapper;
        this.breederMapper = breederMapper;
        this.judgingMapper = judgingMapper;
        this.dogShowingMapper = dogShowingMapper;
    }

    public DogDTO dogToDTO(int showdayId, Dog dog){
        List<DogShowing> dogShowingList = new ArrayList<>();
        for(Entry entry: dog.getEntryList()){
            dogShowingList.addAll(entry.getDogShowings());
        }
        List<JudgingDTO> judgingDTOList = new ArrayList<>();
        List<DogShowingDTO> dogShowingDTOList = new ArrayList<>();
        for(DogShowing dogShowing: dogShowingList){

            if(dogShowing.getEntry().getShowDay().getId() == showdayId){
                judgingDTOList.add(judgingMapper.toDTO(dogShowing.getJudging()));

                if(dogShowing.getJudging() == null){
                    dogShowingDTOList.add(dogShowingMapper.DogShowingToDto(dogShowing));
                }
            }
        }


        return new DogDTO(
                dog.getId(),
                dog.getName(),
                dog.getNickname(),
                dog.getBirthDate(),
                dog.getSex().toString(),
                dog.getColor(),
                (dog.getImagePath() != null
                ? imageBaseUrl + dog.getImagePath()
                : null),
                dog.getBreed().getName(),
                fciGroupMapper.dogFCIGroupToDTO(dog.getBreed().getFciGroup()),
                breederMapper.breederToDTO(dog.getBreeder()),
                judgingDTOList,
                dogShowingDTOList
        );
    }
}
