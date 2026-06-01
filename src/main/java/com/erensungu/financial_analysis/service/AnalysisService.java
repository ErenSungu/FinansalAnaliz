package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.entity.StockPrice;
import com.erensungu.financial_analysis.repository.StockPriceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalysisService {

    private final StockPriceRepository stockPriceRepository;

    public AnalysisService(StockPriceRepository stockPriceRepository) {
        this.stockPriceRepository = stockPriceRepository;
    }

    // SMA (Basit Hareketli Ortalama) Hesaplayan Fonksiyon
    public Double calculateSMA(String symbol, int period) {
        // İlgili hissenin tüm geçmişini yeniden eskiye doğru getir
        List<StockPrice> history = stockPriceRepository.findBySymbolOrderByRecordDateDesc(symbol + ".IS");

        // Eğer istenen periyot kadar kayıt yoksa hata fırlat
        if (history.size() < period) {
            throw new IllegalArgumentException(symbol + " için yeterli veri yok! En az " + period + " kayıt gerekiyor, ancak " + history.size() + " kayıt var.");
        }

        // Sadece son 'period' kadar kaydı al, fiyatlarını topla ve ortalamasını bul
        return history.stream()
                .limit(period) // Sadece son N kaydı al
                .mapToDouble(StockPrice::getPrice) // Kayıtların içinden sadece fiyatları (Double) çek
                .average() // Ortalamasını al
                .orElse(0.0); // Eğer bir sorun çıkarsa 0.0 dön
    }
}