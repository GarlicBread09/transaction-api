package com.james.vishka.transaction_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExchangeRateResponse {
    @JsonProperty("data")
    private List<ExchangeRateData> data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExchangeRateData {

        @JsonProperty("country_currency_desc")
        private String countryCurrencyDesc;

        @JsonProperty("exchange_rate")
        private BigDecimal exchangeRate;

        @JsonProperty("record_date")
        private String recordDate;
    }
}
