package com.voltspot.booking.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.voltspot.booking.dto.StationResponse;
import com.voltspot.booking.dto.ConnectorResponse;

@Service
public class StationClientService {

    private final RestClient stationRestClient;

    public StationClientService(RestClient stationRestClient) {
        this.stationRestClient = stationRestClient;
    }

    public StationResponse getStation(Long stationId) {
        try {
            return stationRestClient.get()
                    .uri("/api/stations/{id}", stationId)
                    .retrieve()
                    .body(StationResponse.class);

        } catch (RestClientException ex) {
            throw new RuntimeException(
                    "Unable to fetch station details from Station Service!");
        }
    }

    public ConnectorResponse getConnector(Long connectorId) {
        try {
            return stationRestClient.get()
                    .uri("/api/connectors/{id}", connectorId)
                    .retrieve()
                    .body(ConnectorResponse.class);

        } catch (RestClientException ex) {
            throw new RuntimeException(
                    "Unable to fetch connector details from Station Service!");
        }
    }
}
