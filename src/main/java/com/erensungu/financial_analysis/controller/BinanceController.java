package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.service.BinanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/binance")
public class BinanceController {

    private final BinanceService binanceService;

    public BinanceController(BinanceService binanceService) {
        this.binanceService = binanceService;
    }

    @GetMapping("/price")
    public Mono<String> getPrice(@RequestParam String symbol) {
        return binanceService.getPrice(symbol);
    }
}