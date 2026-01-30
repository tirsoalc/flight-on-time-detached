package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.airport.dto.AirportResponse;
import com.yappingx.prediction.service.AirportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class AirportController {

    @Autowired
    private AirportService service;

    @GetMapping("/airports")
    public ResponseEntity<List<AirportResponse>> getAllAirports() {
        log.info("Received request to get all airports");
        List<AirportResponse> response = service.getAllAirports();
        log.debug("Retrieved {} airports", response.size());
        return ResponseEntity.ok(response);
    }
}
