package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.airline.dto.AirlineResponse;
import com.yappingx.prediction.service.AirlineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/airlines")
public class AirlineController {

    @Autowired
    private AirlineService service;

    @GetMapping
    public ResponseEntity<List<AirlineResponse>> getAirlines() {
        List<AirlineResponse> response = service.getAllAirlines();
        return ResponseEntity.ok(response);
    }
}
