package org.example.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/api/hello-world")
    public String hello() {
        return "Hello World. Det virker sgu!!";
    }
}
