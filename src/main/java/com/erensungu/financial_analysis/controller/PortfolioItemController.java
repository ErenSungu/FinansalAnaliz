package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.entity.PortfolioItem;
import com.erensungu.financial_analysis.service.PortfolioItemService;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/portfolio-items")
public class PortfolioItemController {

    private final PortfolioItemService portfolioItemService;

    public PortfolioItemController(PortfolioItemService portfolioItemService) {
        this.portfolioItemService = portfolioItemService;
    }

    // Bir cüzdandaki tüm varlıkları getir.
    // GET http://localhost:8080/api/portfolio-items/portfolio/1
    @GetMapping("/portfolio/{portfolioId}")
    public List<PortfolioItem> getItemsByPortfolio(@PathVariable Long portfolioId) {
        return portfolioItemService.getItemsByPortfolio(portfolioId);
    }

    // Cüzdana yeni hisse/coin ekle veya üzerine ilave et.
    // POST http://localhost:8080/api/portfolio-items/user/1/portfolio/1/add
    @PostMapping("/user/{userId}/portfolio/{portfolioId}/add")
    public PortfolioItem addAssetToPortfolio(
            @PathVariable Long userId,
            @PathVariable Long portfolioId,
            @RequestBody AddAssetRequest request) { // Gelen JSON'ı aşağıdaki çantaya doldurur

        return portfolioItemService.addAssetToPortfolio(
                userId, portfolioId, request.getSymbol(), request.getQuantity(), request.getPrice()
        );
    }

    // Portföyden varlık satma.
    // POST http://localhost:8080/api/portfolio-items/user/1/portfolio/1/sell
    @PostMapping("/user/{userId}/portfolio/{portfolioId}/sell")
    public PortfolioItem sellAssetFromPortfolio(
            @PathVariable Long userId,
            @PathVariable Long portfolioId,
            @RequestBody AddAssetRequest request) {

        return portfolioItemService.sellAssetFromPortfolio(
                userId, portfolioId, request.getSymbol(), request.getQuantity(), request.getPrice()
        );
    }

    // Data Transfer Object
    // Müşteriden sadece Sembol, Adet ve Fiyat bilgilerini almak için oluşturduğumuz yapı.
    @Data
    public static class AddAssetRequest {
        private String symbol;
        private BigDecimal quantity;
        private BigDecimal price;
    }
}