package com.yappingx.prediction.service;

import com.yappingx.prediction.domain.flight.dto.FlightPredictionResponse;
import com.yappingx.prediction.domain.flight.dto.FlightRequest;
import com.yappingx.prediction.infra.client.datascience.FlightPredictionMapper;
import com.yappingx.prediction.infra.client.datascience.dto.DataScienceApiRequest;
import com.yappingx.prediction.infra.client.datascience.dto.DataScienceApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FlightPredictionService {

    @Autowired
    private DataScienceClientService dataScienceClientService;

    @Autowired
    private AirportService airportService;

    @Autowired
    private AirlineService airlineService;

    public FlightPredictionResponse predictDelay(FlightRequest flightRequest) {
        log.info("Starting flight delay prediction for flight: {} from {} to {}",
                 flightRequest.airline(), flightRequest.origin(), flightRequest.destination());

        DataScienceApiRequest apiRequest = buildDataScienceApiRequest(flightRequest);
        log.debug("Built Data Science API request for flight: {}", flightRequest.airline());

        DataScienceApiResponse apiResponse = dataScienceClientService.callDataScienceApi(apiRequest);
        log.info("Completed flight delay prediction for flight: {} from {} to {}, prediction: {}",
                 flightRequest.airline(), flightRequest.origin(), flightRequest.destination(), apiResponse.previsao());

        return FlightPredictionMapper.toFlightPredictionResponse(apiResponse);
    }

    private DataScienceApiRequest buildDataScienceApiRequest(FlightRequest flightRequest) {
        log.debug("Building Data Science API request for flight: {}", flightRequest.airline());

        String airlineName = airlineService.getAirlineByName(flightRequest.airline()).name();
        log.debug("Resolved airline name: {}", airlineName);

        String airportOriginFullName = airportService.getAirportByIataCode(flightRequest.origin()).fullName();
        log.debug("Resolved origin airport: {}", airportOriginFullName);

        String airportDestinationFullName = airportService.getAirportByIataCode(flightRequest.destination()).fullName();
        log.debug("Resolved destination airport: {}", airportDestinationFullName);

        DataScienceApiRequest apiRequest = FlightPredictionMapper.toDsApiRequest(
                flightRequest,
                airlineName,
                airportOriginFullName,
                airportDestinationFullName);

        log.debug("Created Data Science API request for flight: {}", flightRequest.airline());
        return apiRequest;
    }

}
