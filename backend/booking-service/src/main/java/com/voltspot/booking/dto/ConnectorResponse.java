package com.voltspot.booking.dto;

public class ConnectorResponse {

    private Long id;

    private Double chargingPower;

    private String connectorType;

    private String status;

    private StationResponse station;

    public ConnectorResponse() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getChargingPower() {
        return chargingPower;
    }

    public void setChargingPower(Double chargingPower) {
        this.chargingPower = chargingPower;
    }

    public String getConnectorType() {
        return connectorType;
    }

    public void setConnectorType(String connectorType) {
        this.connectorType = connectorType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public StationResponse getStation() {
        return station;
    }

    public void setStation(StationResponse station) {
        this.station = station;
    }
}
