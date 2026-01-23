package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.airport.dto.AirportResponse;
import com.yappingx.prediction.service.AirportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AirportController {

    @Autowired
    private AirportService service;

    @GetMapping("/airports")
    public ResponseEntity<List<AirportResponse>> getAllAirports() {
        List<AirportResponse> response = service.getAllAirports();
        return ResponseEntity.ok(response);
    }
}
