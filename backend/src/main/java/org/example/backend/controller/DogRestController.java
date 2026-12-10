package org.example.backend.controller;

import org.example.backend.model.dto.dogDTO.DogDTO;
import org.example.backend.service.dogService.DogService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/showday/{showDayId}/dog")
@CrossOrigin("*")
public class DogRestController {
    private final DogService dogService;

    public DogRestController(DogService dogService) {
        this.dogService = dogService;
    }

    @GetMapping("/{dog_id}")
    @ResponseBody
    public DogDTO findDogById(@PathVariable int showDayId, @PathVariable int dog_id){
        return dogService.getDogById(showDayId, dog_id);
    }
}
