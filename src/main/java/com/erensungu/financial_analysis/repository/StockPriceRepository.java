package com.erensungu.financial_analysis.repository;

import com.erensungu.financial_analysis.entity.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    // Sembole göre filtrele ve kayıt tarihine göre yeniden eskiye sırala
    List<StockPrice> findBySymbolOrderByRecordDateDesc(String symbol);
}