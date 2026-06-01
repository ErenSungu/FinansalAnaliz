package com.erensungu.financial_analysis.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class BinanceService {

    private final WebClient webClient;

    public BinanceService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public Mono<String> getPrice(String symbol) {

        String targetUrl = "https://api.binance.com/api/v3/ticker/price?symbol=" + symbol;

        String proxyUrl = "https://api.allorigins.win/raw?url=" + targetUrl;

        return this.webClient.get()
                .uri(proxyUrl)
                .retrieve()
                .bodyToMono(String.class);
    }
}