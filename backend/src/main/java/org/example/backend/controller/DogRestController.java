package org.example.backend.controller;

import org.example.backend.model.dto.dogDTO.DogDTO;
import org.example.backend.service.dogService.DogService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/showday/{showday_id}/dog")
@CrossOrigin("*")
public class DogRestController {
    private final DogService dogService;

    public DogRestController(DogService dogService) {
        this.dogService = dogService;
    }

    @GetMapping("/{dog_id}")
    @ResponseBody
    public DogDTO findDogById(@PathVariable int showday_id, @PathVariable int dog_id){
        return dogService.getDogById(showday_id, dog_id);
    }
}
