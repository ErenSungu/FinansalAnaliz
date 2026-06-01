package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.dto.BistPriceResponse;
import com.erensungu.financial_analysis.entity.StockPrice;
import com.erensungu.financial_analysis.repository.StockPriceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BistService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final StockPriceRepository stockPriceRepository;

    // Constructor'a repository parametre olarak eklendi (Spring otomatik olarak bağlayacak)
    public BistService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper, StockPriceRepository stockPriceRepository) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.stockPriceRepository = stockPriceRepository;
    }

    public Mono<BistPriceResponse> getPrice(String symbol) {
        String formattedSymbol = symbol.toUpperCase() + ".IS";
        String targetUrl = "https://query1.finance.yahoo.com/v8/finance/chart/" + formattedSymbol;

        return this.webClient.get()
                .uri(targetUrl)
                .retrieve()
                .bodyToMono(String.class)
                .map(json -> {
                    // Gelen ham JSON verisini parçalayıp DTO'ya dönüştürür
                    BistPriceResponse response = parseJsonResponse(json);

                    // Parçalanan bu veriyi arka planda veritabanına kaydeder
                    saveToDatabase(response);

                    // Kullanıcıya göstermek üzere DTO nesnesini döner
                    return response;
                });
    }

    private BistPriceResponse parseJsonResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode meta = root.path("chart").path("result").get(0).path("meta");

            BistPriceResponse response = new BistPriceResponse();
            response.setSymbol(meta.path("symbol").asText());
            response.setCurrentPrice(meta.path("regularMarketPrice").asDouble());
            response.setCurrency(meta.path("currency").asText());
            response.setLongName(meta.path("longName").asText());
            response.setRegularMarketDayHigh(meta.path("regularMarketDayHigh").asDouble());
            response.setRegularMarketDayLow(meta.path("regularMarketDayLow").asDouble());

            return response;
        } catch (Exception e) {
            throw new RuntimeException("JSON parçalanamadı: " + e.getMessage());
        }
    }

    // DTO'dan gelen verileri Entity nesnesine dönüştürüp veritabanına kaydetme
    private void saveToDatabase(BistPriceResponse response) {
        StockPrice stockPrice = new StockPrice();
        stockPrice.setSymbol(response.getSymbol());
        stockPrice.setPrice(response.getCurrentPrice());
        stockPrice.setCurrency(response.getCurrency());
        stockPrice.setCompanyName(response.getLongName());
        stockPrice.setRecordDate(LocalDateTime.now());

        stockPriceRepository.save(stockPrice); // Veritabanına INSERT
    }

    public Mono<List<StockPrice>> getStockHistory(String symbol) {
        String formattedSymbol = symbol.toUpperCase() + ".IS";

        // Projen WebFlux (Reactive) olduğu için blocking olan JPA çağrısını Mono ile sarmallıyoruz
        return Mono.fromCallable(() -> stockPriceRepository.findBySymbolOrderByRecordDateDesc(formattedSymbol));
    }

}