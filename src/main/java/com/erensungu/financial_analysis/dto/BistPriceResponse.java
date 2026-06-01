package com.erensungu.financial_analysis.dto;

import lombok.Data;

@Data
public class BistPriceResponse {
    private String symbol;
    private Double currentPrice;
    private String currency;
    private String longName;
    private Double regularMarketDayHigh;
    private Double regularMarketDayLow;
}