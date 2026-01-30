package com.yappingx.prediction.service;

import com.yappingx.prediction.domain.airline.AirlineRepository;
import com.yappingx.prediction.domain.airline.dto.AirlineResponse;
import com.yappingx.prediction.domain.exception.AirlineNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AirlineService {

    @Autowired
    private AirlineRepository repository;

    @Cacheable(value = "airlineResponseList")
    public List<AirlineResponse> getAllAirlines() {
        log.debug("Fetching all airlines from repository");
        List<AirlineResponse> airlines = repository.findAll()
                .stream()
                .map(a -> new AirlineResponse(a.getName()))
                .toList();
        log.debug("Retrieved {} airlines", airlines.size());
        return airlines;
    }

    public AirlineResponse getAirlineByName(String name) {
        log.debug("Fetching airline by name: {}", name);
        return repository.findByName(name)
                .map(a -> {
                    log.debug("Found airline: {}", a.getName());
                    return new AirlineResponse(a.getName());
                })
                .orElseThrow(() -> {
                    log.warn("Airline not found: {}", name);
                    return new AirlineNotFoundException("Companhia aérea não encontrada");
                });
    }

}
