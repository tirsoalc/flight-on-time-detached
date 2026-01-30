package com.yappingx.prediction.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("generate_204")
public class Generate204Controller {

    @GetMapping
    public ResponseEntity<?> check(){
        log.debug("Health check endpoint called");
        return ResponseEntity.noContent().build();
    }
}
