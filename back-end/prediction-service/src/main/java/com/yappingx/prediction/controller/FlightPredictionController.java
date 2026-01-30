package com.yappingx.prediction.controller;

import com.yappingx.prediction.domain.flight.dto.FlightPredictionResponse;
import com.yappingx.prediction.domain.flight.dto.FlightRequest;
import com.yappingx.prediction.service.FlightPredictionService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/predict")
public class FlightPredictionController {

    @Autowired
    private FlightPredictionService flightPredictionService;

    @PostMapping
    public ResponseEntity<FlightPredictionResponse> predictFlightDelay(@RequestBody @Valid FlightRequest flightRequest) {
        log.info("Received flight prediction request for flight: {} from {} to {}",
                 flightRequest.airline(), flightRequest.origin(), flightRequest.destination());
        FlightPredictionResponse response = flightPredictionService.predictDelay(flightRequest);
        log.info("Successfully processed flight prediction for flight: {} from {} to {}, prediction: {}",
                 flightRequest.airline(), flightRequest.origin(), flightRequest.destination(), response.prediction());
        return ResponseEntity.ok(response);
    }

}

