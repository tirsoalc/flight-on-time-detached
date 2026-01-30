package com.yappingx.prediction.service;

import com.yappingx.prediction.domain.exception.DataScienceApiOfflineException;
import com.yappingx.prediction.infra.client.datascience.DataScienceClientInterface;
import com.yappingx.prediction.infra.client.datascience.dto.DataScienceApiRequest;
import com.yappingx.prediction.infra.client.datascience.dto.DataScienceApiResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DataScienceClientService {

    @Autowired
    private DataScienceClientInterface client;

    @CircuitBreaker(name = "externalService", fallbackMethod = "fallbackCallDataScienceApi")
    public DataScienceApiResponse callDataScienceApi(DataScienceApiRequest apiRequest) {
        log.info("Calling Data Science API for flight prediction");
        log.debug("Data Science API request: airline={}, origin={}, destination={}",
                  apiRequest.companhia(), apiRequest.origem(), apiRequest.destino());
        DataScienceApiResponse response = client.getFlightPrediction(apiRequest);
        log.info("Received response from Data Science API");
        log.debug("Data Science API response: prediction={}, probability={}",
                  response.previsao(), response.probabilidade());
        return response;
    }

    public DataScienceApiResponse fallbackCallDataScienceApi(DataScienceApiRequest apiRequest, Throwable t) {
        log.error("Fallback method called for Data Science API call", t);
        if(t instanceof CallNotPermittedException) {
            log.error("Circuit breaker is open, call to Data Science service interrupted");
            throw new DataScienceApiOfflineException("O circuito está aberto. Chamada ao serviço de Data Science interrompida");
        }

        log.error("Data Science service is unavailable");
        throw new DataScienceApiOfflineException("O serviço de Data Science está fora do ar");
    }
}
