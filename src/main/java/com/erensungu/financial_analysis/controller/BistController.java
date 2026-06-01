package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.dto.BistPriceResponse; // Bu importu eklediğinden emin ol
import com.erensungu.financial_analysis.entity.StockPrice;
import com.erensungu.financial_analysis.service.BistService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/bist")
public class BistController {

    private final BistService bistService;

    public BistController(BistService bistService) {
        this.bistService = bistService;
    }

    @GetMapping("/price")
    public Mono<BistPriceResponse> getPrice(@RequestParam String symbol) { // String yerine BistPriceResponse yazdık
        return bistService.getPrice(symbol);
    }

    @GetMapping("/history")
    public Mono<List<StockPrice>> getStockHistory(@RequestParam String symbol) {
        return bistService.getStockHistory(symbol);
    }
}