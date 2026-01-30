package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.airline.dto.AirlineResponse;
import com.yappingx.prediction.service.AirlineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/airlines")
public class AirlineController {

    @Autowired
    private AirlineService service;

    @GetMapping
    public ResponseEntity<List<AirlineResponse>> getAirlines() {
        log.info("Received request to get all airlines");
        List<AirlineResponse> response = service.getAllAirlines();
        log.debug("Retrieved {} airlines", response.size());
        return ResponseEntity.ok(response);
    }
}
