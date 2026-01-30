package com.yappingx.prediction.service;

import com.yappingx.prediction.domain.exception.AirportNotFoundException;
import com.yappingx.prediction.domain.airport.AirportRepository;
import com.yappingx.prediction.domain.airport.dto.AirportResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AirportService {

    @Autowired
    private AirportRepository repository;

    @Cacheable(value = "airportResponseList")
    public List<AirportResponse> getAllAirports() {
        log.debug("Fetching all airports from repository");
        List<AirportResponse> airports = repository.findAll()
                .stream()
                .map(a -> new AirportResponse(a.getIataCode(), a.getFullName()))
                .toList();
        log.debug("Retrieved {} airports", airports.size());
        return airports;
    }

    @Cacheable(value = "airportResponse", key = "#iataCode")
    public AirportResponse getAirportByIataCode(String iataCode) {
        log.debug("Fetching airport by IATA code: {}", iataCode);
        return repository.findByIataCode(iataCode)
                .map(a -> {
                    log.debug("Found airport: {} ({})", a.getIataCode(), a.getFullName());
                    return new AirportResponse(a.getIataCode(), a.getFullName());
                })
                .orElseThrow(() -> {
                    log.warn("Airport not found: {}", iataCode);
                    return new AirportNotFoundException("Aeroporto não encontrado: " + iataCode);
                });
    }
}
