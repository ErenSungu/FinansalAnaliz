package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.service.AnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    // Örnek İstek: GET /api/analysis/sma?symbol=THYAO&period=5
    @GetMapping("/sma")
    public ResponseEntity<?> getSimpleMovingAverage(
            @RequestParam String symbol,
            @RequestParam(defaultValue = "5") int period) { // Kullanıcı periyot girmezse varsayılan 5 olsun

        try {
            Double smaResult = analysisService.calculateSMA(symbol, period);
            return ResponseEntity.ok(symbol + " hissesinin son " + period + " kayda göre Basit Hareketli Ortalaması (SMA): " + smaResult + " TRY");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}