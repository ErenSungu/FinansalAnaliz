package com.erensungu.financial_analysis.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class BistScheduler {

    private final BistService bistService;

    // Takip etmek istediğimiz borsa hisselerinin listesi
    private final List<String> targetStocks = Arrays.asList("THYAO", "EREGL", "ASELS", "GARAN");

    public BistScheduler(BistService bistService) {
        this.bistService = bistService;
    }

    // Bu metodun her 10 saniyede bir otomatik çalır
    @Scheduled(fixedRate = 10000)
    public void collectStockPricesAutomatically() {
        System.out.println(">>> Otomatik veri toplama görevi başladı... <<<");

        for (String stock : targetStocks) {
            bistService.getPrice(stock)
                    .subscribe(
                            response -> System.out.println("Başarıyla kaydedildi: " + stock + " -> " + response.getCurrentPrice() + " TRY"),
                            error -> System.err.println("Hata oluştu (" + stock + "): " + error.getMessage())
                    );
        }
    }
}