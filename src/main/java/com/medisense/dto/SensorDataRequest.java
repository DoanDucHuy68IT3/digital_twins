package com.medisense.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record SensorDataRequest(

        @JsonProperty("macAddress")
        @JsonAlias("mac_address")
        String macAddress,

        @JsonProperty("status")
        String status,

        @JsonProperty("temperature")
        BigDecimal temperature,

        @JsonProperty("humidity")
        BigDecimal humidity,

        @JsonProperty("soilMoisture")
        @JsonAlias("soil_moisture")
        BigDecimal soilMoisture,

        @JsonProperty("rain")
        Integer rain

) {
}